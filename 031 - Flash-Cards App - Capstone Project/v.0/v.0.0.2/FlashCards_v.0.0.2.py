import pandas as pd
import os
from tkinter import *
import random as rd
from datetime import datetime
import webbrowser

# Palette "Notion style" (images/*.svg)
BACKGROUND_COLOR = "#E8ECE6"
front_side_color = "#FCFBF9"
back_side_color = "#354035"
FRONT_TEXT = "#262B28"
BACK_TEXT = "#ECEAE4"
LINK_COLOR = "#5C665E"
CARD_Y = 276  # Kartenmitte: Karte (800x500) beginnt bei y=26, darüber Platz für den Hilfe-Link


def word_font(text):
    """Kleinere Schrift für lange Einträge, damit umbrochene Zeilen unter dem Titel bleiben."""
    n = len(str(text))
    return ("Arial", 60 if n <= 12 else 44 if n <= 24 else 32, "bold")


HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.join(HERE, "..", "..")  # 031


def dictionary_dir(version):
    """Full set first (<FLASHCARDS_DATA> or 031/dictionaries_and_tools/dictionaries), else the demo set; <set>/v.0/<version>/data."""
    sets = (os.environ.get("FLASHCARDS_DATA"), os.path.join(ROOT, "dictionaries_and_tools", "dictionaries"),
            os.environ.get("FLASHCARDS_DEMO"), os.path.join(ROOT, "demo_dictionaries"))
    dirs = [os.path.abspath(os.path.join(s, "v.0", version, "data")) for s in sets if s]
    return next((d for d in dirs if os.path.isfile(os.path.join(d, "De_Ru.csv"))), dirs[-1])


# CSV-Datei laden; neue Spaltennamen -> die alten Namen dieses Programms
COLUMNS = {"Weight": "Häufigkeit", "Word_1": "Deutsch", "Part_1": "Wortart de", "Word_2": "Russisch", "Part_2": "Wortart ru"}
data = pd.read_csv(os.path.join(dictionary_dir("v.0.0.2"), "De_Ru.csv")).rename(columns=COLUMNS).fillna("")
to_learn = data.to_dict(orient="records")


class FlashcardApp:
    def __init__(self):
        self.card_side = "front"
        self.session_start = datetime.now()  # Übungsdauer = ganze Sitzung
        self.window = Tk()
        self.window.title("Flashcards")
        self.window.config(padx=50, pady=50, bg=BACKGROUND_COLOR)

        self.canvas = Canvas(width=800, height=526, bg=BACKGROUND_COLOR, highlightthickness=0)
        self.card_front_img = PhotoImage(file=os.path.join(HERE, "images", "card_front.png"))
        self.card_back_img = PhotoImage(file=os.path.join(HERE, "images", "card_back.png"))
        self.canvas.create_image(400, CARD_Y, image=self.card_front_img)
        self.canvas.grid(row=0, column=0, columnspan=5, pady=(0, 10))  # Abstand Karte - Knöpfe

        # Initialisiere Help-Label VOR dem Aufruf von display_card()
        # Hilfe-Link als Canvas-Text: ohne eigenen Hintergrund, 4 px über der Karte
        self.canvas.tag_bind("help", "<Button-1>", self.open_help)
        self.canvas.tag_bind("help", "<Enter>", lambda e: self.canvas.config(cursor="hand2"))
        self.canvas.tag_bind("help", "<Leave>", lambda e: self.canvas.config(cursor=""))

        self.current_card = rd.choice(to_learn)  # Aktuelle Karte wählen
        self.display_card()  # Nach der Initialisierung aufrufen

        self.unknown_count = 0
        self.unknown_label = Label(text=f"{self.unknown_count}", font=("Arial", 24), bg=BACKGROUND_COLOR, fg=FRONT_TEXT)
        self.unknown_label.grid(row=1, column=0)
        self.cross_image = PhotoImage(file=os.path.join(HERE, "images", "wrong.png"))
        self.unknown_button = Button(image=self.cross_image, highlightthickness=0, bd=0, relief="flat", bg=BACKGROUND_COLOR, activebackground=BACKGROUND_COLOR, command=self.mark_unknown)
        self.unknown_button.grid(row=1, column=1, padx=20)

        self.timer_label = Label(text="00.0", font=("Arial", 24), bg=BACKGROUND_COLOR, fg=FRONT_TEXT)
        self.timer_label.grid(row=1, column=2)

        self.check_image = PhotoImage(file=os.path.join(HERE, "images", "right.png"))
        self.known_button = Button(image=self.check_image, highlightthickness=0, bd=0, relief="flat", bg=BACKGROUND_COLOR, activebackground=BACKGROUND_COLOR, command=self.mark_known)
        self.known_button.grid(row=1, column=3, padx=20)

        self.known_count = 0
        self.known_label = Label(text=f"{self.known_count}", font=("Arial", 24), bg=BACKGROUND_COLOR, fg=FRONT_TEXT)
        self.known_label.grid(row=1, column=4)

        self.start_timer()

        self.window.protocol("WM_DELETE_WINDOW", self.on_closing)


    # Gewichtete Auswahl
    def weighted_choice(self):
        weights = data["Häufigkeit"].tolist()  # Gewichte aus der Häufigkeitsspalte
        records = data.to_dict(orient="records")  # Alle Spalten als Dictionary
        # Gewichtete Auswahl
        selected_record = rd.choices(records, weights=weights, k=1)[0]
        return selected_record

    def open_help(self, event=None):
        help_file_path = os.path.join(HERE, "help", "FlashcardsHilfe.html")
        if os.path.exists(help_file_path):
            webbrowser.open("file://" + help_file_path)  # alle Betriebssysteme
        else:
            print("Hilfe-Datei nicht gefunden.")

    def draw_help(self):
        self.canvas.create_text(400, CARD_Y - 250 - 4, text="Hilfe / Справка", font=("Arial", 12),
                                fill=LINK_COLOR, anchor="s", tags="help")

    def display_card(self):
        # Kartenanzeige aktualisieren
        if self.card_side == "front":
            self.canvas.delete("all")
            self.canvas.create_image(400, CARD_Y, image=self.card_front_img)
            self.canvas.create_text(400, 120, text="Deutsch", font=("Arial", 24), fill=FRONT_TEXT)
            self.canvas.create_text(400, 150, text=self.current_card["Wortart de"], font=("Arial", 18), fill=FRONT_TEXT)
            self.canvas.create_text(400, 263, text=self.current_card["Deutsch"], font=word_font(self.current_card["Deutsch"]), fill=FRONT_TEXT, width=700, justify="center")
            self.draw_help()
        else:
            self.canvas.delete("all")
            self.canvas.create_image(400, CARD_Y, image=self.card_back_img)
            self.canvas.create_text(400, 120, text="Русский", font=("Arial", 24), fill=BACK_TEXT)
            self.canvas.create_text(400, 150, text=self.current_card["Wortart ru"], font=("Arial", 18), fill=BACK_TEXT)
            self.canvas.create_text(400, 230, text=self.current_card["Russisch"], font=word_font(self.current_card["Russisch"]), fill=BACK_TEXT, width=700, justify="center")
            self.draw_help()

    def next_card(self):
        # Neue Karte auswählen
        self.current_card = self.weighted_choice()
        self.card_side = "front"
        self.display_card()
        self.start_timer()

    def mark_unknown(self):
        if self.card_side == "front":
            self.card_side = "back"
            self.display_card()
        else:
            self.unknown_count += 1
            self.unknown_label.config(text=f"{self.unknown_count}")
            self.next_card()

    def mark_known(self):
        self.known_count += 1
        self.known_label.config(text=f"{self.known_count}")
        self.next_card()

    def start_timer(self):
        self.timer_value = 0.1
        self.update_timer()

    def update_timer(self):
        if self.timer_value > 0:
            self.timer_label.config(text=f"{self.timer_value:.1f}")
            self.timer_value += 0.1
            self.window.after(100, self.update_timer)
        else:
            self.timer_label.config(text="00.0")

    def save_statistics(self):
        current_time = datetime.now()
        date = current_time.strftime("%d.%m.%Y")
        time_str = current_time.strftime("%H:%M:%S")
        duration = (current_time - self.session_start).total_seconds()  # Sitzung in Sekunden
        duration_str = f"{int(duration // 60):02d}:{int(duration % 60):02d}"

        data = {
            "Datum": [date],
            "Zeit": [time_str],
            "Übungsdauer": [duration_str],
            "Richtig": [self.known_count],
            "Falsch": [self.unknown_count]
        }

        df = pd.DataFrame(data)

        # Überprüfen, ob die Datei existiert und gültig ist
        file_path = os.path.join(HERE, "data", "achievements.csv")
        if not os.path.isfile(file_path) or os.path.getsize(file_path) == 0:
            # Datei nicht vorhanden oder leer, neu erstellen
            df.to_csv(file_path, index=False)
        else:
            # Datei laden und Daten hinzufügen
            try:
                existing_df = pd.read_csv(file_path)
                combined_df = pd.concat([existing_df, df])
                combined_df.to_csv(file_path, index=False)
            except pd.errors.EmptyDataError:
                # Falls die Datei leer ist, neu schreiben
                df.to_csv(file_path, index=False)

    def on_closing(self):
        self.save_statistics()
        self.window.destroy()


if __name__ == "__main__":
    app = FlashcardApp()
    app.window.mainloop()