/*
 * Projekt 2, Quoridor med MVC, extrauppgift X2: startar spelet med designmönstret Observer.
 * Alla .java-filer i projektet måste ligga i samma mapp.
 *
 *   javac ObserverMain.java
 *   java ObserverMain
 *
 * Samma spel visas både i fönstret och i terminalen, och kan styras från vilket
 * som helst av dem: klick i fönstret eller kommandon som "move 2 5" i terminalen.
 * Det är modellen som meddelar båda vyerna när något har ändrats.
 */
public class ObserverMain {

    // Skapar modellen och vyerna, registrerar vyerna hos modellen och startar spelet.
    public static void main(String[] args) {
        ObservableModel model = new ObservableModel();
        MyView view = new MyView(model);
        model.addObserver(view);
        view.start();

        // Samma spel i terminalen: en textvy som också är registrerad hos modellen,
        // och en textcontroller så att spelet kan styras därifrån
        MyTextView textView = new MyTextView(model);
        model.addObserver(textView);
        ControllerInterface textController = new TextController(model, textView);
        textController.start();
    }
}
