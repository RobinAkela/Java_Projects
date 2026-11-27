/*
 * Projekt 2, Quoridor med MVC: vyns interface.
 *
 * En vy visar spelet. Den hämtar själv allt den behöver från modellen,
 * så controllern behöver bara säga till när den ska rita om.
 * TextView (den riktiga vyn) och MockView (en låtsasvy som används medan den
 * riktiga vyn skrivs) implementerar båda interfacet. I uppgift 2 gör GUI:t det också.
 */
public interface ViewInterface {

    // Ritar om brädet, väggarna som är kvar och modellens meddelande.
    void refresh();

    // Visar ett meddelande som inte kommer från modellen, t.ex. "Unknown command".
    void showMessage(String text);
}
