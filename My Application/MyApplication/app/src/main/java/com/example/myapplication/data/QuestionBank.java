package com.example.myapplication.data;

import java.util.Arrays;
import java.util.List;

public class QuestionBank {

    private static QuestionBank instance;

    public static QuestionBank getInstance() {
        if (instance == null) {
            instance = new QuestionBank();
        }
        return instance;
    }

    public List<Question> getQuestions() {
        return Arrays.asList(

                // ========== CULTURE GENERALE ==========
                new Question(
                        "Who is the creator of Android?",
                        Arrays.asList("Andy Rubin", "Steve Wozniak", "Jake Wharton", "Paul Smith"),
                        0,
                        "Culture"
                ),
                new Question(
                        "When did the first man land on the moon?",
                        Arrays.asList("1958", "1962", "1967", "1969"),
                        3,
                        "Culture"
                ),
                new Question(
                        "What is the house number of The Simpsons?",
                        Arrays.asList("42", "101", "666", "742"),
                        3,
                        "Culture"
                ),
                new Question(
                        "Who painted the Mona Lisa?",
                        Arrays.asList("Michelangelo", "Leonardo Da Vinci", "Raphael", "Caravaggio"),
                        1,
                        "Culture"
                ),
                new Question(
                        "What is the country top-level domain of Belgium?",
                        Arrays.asList(".bg", ".bm", ".bl", ".be"),
                        3,
                        "Culture"
                ),

                // ========== SCIENCES ==========
                new Question(
                        "Combien y a-t-il de planetes dans le systeme solaire?",
                        Arrays.asList("7", "8", "9", "10"),
                        1,
                        "Sciences"
                ),
                new Question(
                        "Quelle est la formule chimique de l'eau?",
                        Arrays.asList("CO2", "O2", "H2O", "NaCl"),
                        2,
                        "Sciences"
                ),
                new Question(
                        "Qui a invente la theorie de la relativite?",
                        Arrays.asList("Newton", "Einstein", "Galilee", "Hawking"),
                        1,
                        "Sciences"
                ),
                new Question(
                        "Combien d'os a le corps humain adulte?",
                        Arrays.asList("206", "212", "189", "300"),
                        0,
                        "Sciences"
                ),
                new Question(
                        "Quel est l'organe le plus grand du corps humain?",
                        Arrays.asList("Le foie", "Le cerveau", "La peau", "Les poumons"),
                        2,
                        "Sciences"
                ),

                // ========== GUYANE ==========
                new Question(
                        "Quelle est la prefecture de la Guyane?",
                        Arrays.asList("Saint-Laurent-du-Maroni", "Kourou", "Cayenne", "Macouria"),
                        2,
                        "Guyane"
                ),
                new Question(
                        "Quel fleuve separe la Guyane du Bresil?",
                        Arrays.asList("Le Maroni", "L'Oyapock", "L'Amazone", "L'Approuague"),
                        1,
                        "Guyane"
                ),
                new Question(
                        "Quel fleuve separe la Guyane du Suriname?",
                        Arrays.asList("Le Maroni", "L'Oyapock", "L'Approuague", "Le Sinnamary"),
                        0,
                        "Guyane"
                ),
                new Question(
                        "Dans quelle ville se trouve le Centre Spatial Guyanais?",
                        Arrays.asList("Cayenne", "Kourou", "Saint-Georges", "Maripasoula"),
                        1,
                        "Guyane"
                ),
                new Question(
                        "Quelle est la population approximative de la Guyane?",
                        Arrays.asList("100 000", "300 000", "600 000", "1 million"),
                        1,
                        "Guyane"
                ),
                new Question(
                        "En quelle annee la Guyane est-elle devenue un departement francais?",
                        Arrays.asList("1789", "1848", "1946", "1958"),
                        2,
                        "Guyane"
                ),

                // ========== SPORT ==========
                new Question(
                        "Combien de joueurs y a-t-il dans une equipe de football sur le terrain?",
                        Arrays.asList("9", "10", "11", "12"),
                        2,
                        "Sport"
                ),
                new Question(
                        "Quel pays a gagne la Coupe du Monde 2018?",
                        Arrays.asList("Bresil", "France", "Allemagne", "Croatie"),
                        1,
                        "Sport"
                ),
                new Question(
                        "Combien de fois Michael Jordan a-t-il gagne la NBA?",
                        Arrays.asList("4", "5", "6", "7"),
                        2,
                        "Sport"
                ),
                new Question(
                        "Combien de temps dure un match de basket NBA?",
                        Arrays.asList("40 minutes", "48 minutes", "60 minutes", "90 minutes"),
                        1,
                        "Sport"
                ),
                new Question(
                        "Quel sportif a remporte le plus de Tours de France?",
                        Arrays.asList("Bernard Hinault", "Lance Armstrong", "Eddy Merckx", "Miguel Indurain"),
                        2,
                        "Sport"
                )
        );
    }
}