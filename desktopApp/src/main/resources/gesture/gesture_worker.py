import argparse
import base64
import json
import sys
import time


def send(message):
    sys.stdout.write(json.dumps(message, separators=(",", ":")) + "\n")
    sys.stdout.flush()


def finger_is_up(landmarks, tip, pip):
    return landmarks[tip].y < landmarks[pip].y - 0.015


def classify_gesture(landmarks):
    index_up = finger_is_up(landmarks, 8, 6)
    middle_up = finger_is_up(landmarks, 12, 10)
    ring_up = finger_is_up(landmarks, 16, 14)
    pinky_up = finger_is_up(landmarks, 20, 18)
    extended = (index_up, middle_up, ring_up, pinky_up)

    if index_up and middle_up and not ring_up and not pinky_up:
        return "OPEN_BROWSER"
    if all(extended):
        return "SELECT"
    if not any(extended):
        return "CLOSE_BROWSER"
    return None


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--camera-index", type=int, default=0)
    parser.add_argument("--width", type=int, default=640)
    parser.add_argument("--height", type=int, default=480)
    args = parser.parse_args()

    try:
        import cv2
        import mediapipe as mp
    except Exception as exc:
        send(
            {
                "type": "error",
                "message": (
                    "Python gesture dependencies are missing. Run "
                    "`python -m pip install -r desktopApp/gesture-requirements.txt`. "
                    + str(exc)
                ),
            }
        )
        return 2

    camera = cv2.VideoCapture(args.camera_index)
    camera.set(cv2.CAP_PROP_FRAME_WIDTH, args.width)
    camera.set(cv2.CAP_PROP_FRAME_HEIGHT, args.height)
    if not camera.isOpened():
        send(
            {
                "type": "error",
                "message": (
                    f"Could not open camera {args.camera_index}. Check OS camera permission "
                    "or set -Dskim.gesture.cameraIndex=<index>."
                ),
            }
        )
        camera.release()
        return 3

    previous_gesture = None
    previous_center = None
    previous_swipe_at = 0.0
    last_frame_at = 0.0
    last_pointer_at = 0.0

    try:
        with mp.solutions.hands.Hands(
            static_image_mode=False,
            max_num_hands=2,
            model_complexity=0,
            min_detection_confidence=0.6,
            min_tracking_confidence=0.55,
        ) as detector:
            send({"type": "status", "status": "ready"})
            while True:
                ok, frame = camera.read()
                if not ok:
                    send({"type": "error", "message": "Camera stopped returning frames."})
                    return 4

                frame = cv2.flip(frame, 1)
                rgb = cv2.cvtColor(frame, cv2.COLOR_BGR2RGB)
                result = detector.process(rgb)
                now = time.monotonic()
                hands = result.multi_hand_landmarks or []
                handedness = result.multi_handedness or []

                if hands:
                    hand = hands[0]
                    center = hand.landmark[9]
                    x = float(min(1.0, max(0.0, center.x)))
                    y = float(min(1.0, max(0.0, center.y)))

                    if now - last_pointer_at >= 0.05:
                        send({"type": "pointer", "visible": True, "x": x, "y": y})
                        last_pointer_at = now

                    confidence = 0.9
                    if handedness and handedness[0].classification:
                        confidence = float(handedness[0].classification[0].score)

                    if previous_center is not None and now - previous_swipe_at >= 0.35:
                        delta_x = x - previous_center[0]
                        if delta_x <= -0.16 or delta_x >= 0.16:
                            send(
                                {
                                    "type": "gesture",
                                    "sign": "SWIPE_LEFT" if delta_x < 0 else "SWIPE_RIGHT",
                                    "confidence": confidence,
                                    "x": x,
                                    "y": y,
                                }
                            )
                            previous_swipe_at = now

                    gesture = classify_gesture(hand.landmark)
                    if gesture is not None and gesture != previous_gesture:
                        send(
                            {
                                "type": "gesture",
                                "sign": gesture,
                                "confidence": confidence,
                                "x": x,
                                "y": y,
                            }
                        )
                    previous_gesture = gesture
                    previous_center = (x, y)
                else:
                    if previous_center is not None:
                        send({"type": "pointer", "visible": False})
                    previous_gesture = None
                    previous_center = None

                if now - last_frame_at >= 0.12:
                    encoded_ok, encoded = cv2.imencode(
                        ".jpg", frame, [int(cv2.IMWRITE_JPEG_QUALITY), 65]
                    )
                    if encoded_ok:
                        send(
                            {
                                "type": "frame",
                                "jpeg": base64.b64encode(encoded).decode("ascii"),
                            }
                        )
                    last_frame_at = now
    except KeyboardInterrupt:
        return 0
    except Exception as exc:
        send({"type": "error", "message": f"Hand tracking stopped: {exc}"})
        return 5
    finally:
        camera.release()

    return 0


if __name__ == "__main__":
    raise SystemExit(main())
