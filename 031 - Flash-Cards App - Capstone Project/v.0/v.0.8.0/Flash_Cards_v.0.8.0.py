# Flash_Cards_v.0.8.0.py
from modules import gui


def main():
    """GUI erstellen und starten."""
    app = gui.FlashcardApp()
    app.run()


if __name__ == "__main__":
    main()