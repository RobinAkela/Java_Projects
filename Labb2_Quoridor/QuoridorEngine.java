import java.util.*;




/**
 * QuoridorEngine innehåller all spel-logik för Quoridor.
 *
 * Klassen är stateless: all information om spelet finns i BoardState.
 */
public final class QuoridorEngine {

    private QuoridorEngine() {}
    /**
     * Kollar om en förflyttning är giltig.
     *
     * Tillåtna drag:
     * 1. Ett steg upp, ner, vänster eller höger.
     * 2. Hopp rakt över motståndaren.
     * 3. Diagonalt drag runt motståndaren om en vägg blockerar
     *    direkt bakom motståndaren.
     */

    public static boolean isValidMove(BoardState s, int player,
				      int toR, int toC) {

	if (player != 1 && player != 2){
	    return false;
	}

	// Måste ligga på brädet
	if (!inside(s, toR, toC)){
	    return false;

	}
	 

	int fromR = (player == 1) ? s.p1r : s.p2r;
	int fromC = (player == 1) ? s.p1c : s.p2c;

	// Målrutan måste vara tom
	if (s.cells[toR][toC] != 0){
	    return false;

	}

	int dr = toR - fromR;
	int dc = toC - fromC;

	int oppR = (player == 1) ? s.p2r : s.p1r;
	int oppC = (player == 1) ? s.p2c : s.p1c;

	/*
	 * ---------------------------------------------------------
	 * 1. Vanligt steg
	 * ---------------------------------------------------------
	 *
	 * Ett steg upp, ner, vänster eller höger.
	 */
	if (Math.abs(dr) + Math.abs(dc) == 1) {
	    return !isBlocked(s, fromR, fromC, toR, toC);
	}


	/*
	 * ---------------------------------------------------------
	 * 2. Rakt hopp över motståndaren
	 * ---------------------------------------------------------
	 *
	 * Exempel:
	 *
	 *       1
	 *       |
	 *       2
	 *       |
	 *       X
	 *
	 * Spelare 1 hoppar över spelare 2.
	 */
	if (Math.abs(dr)==2 || Math.abs(dc) == 2) {

	    int midR = (fromR + toR) / 2;
	    int midC = (fromC + toC) / 2;

	    // Motståndaren måste stå i mitten
	    if (midR != oppR || midC != oppC){
		return false;

	}
		

	    // Det måste vara fri väg fram till motståndaren
	    if (isBlocked(s, fromR, fromC, oppR, oppC)){
		return false;

	}
		

	    // Det måste finnas en ruta bakom motståndaren
	    if (!inside(s, toR, toC)){
		return false;
	    }


	    // Och vägen från motståndaren till målet måste vara fri
	    if (isBlocked(s, oppR, oppC, toR, toC)){
		return false;
	    }
	    return true;
	}


	/*
	 * ---------------------------------------------------------
	 * 3. Diagonalt runt motståndaren
	 * ---------------------------------------------------------
	 *
	 * Detta gäller när motståndaren står direkt framför oss
	 * och vi inte kan hoppa rakt över honom/henne.
	 *
	 * Det kan bero på:
	 *
	 *   a) en vägg bakom motståndaren
	 *
	 *       1
	 *       |
	 *       2
	 *      ███
	 *
	 *   b) brädets kant bakom motståndaren
	 *
	 *       1
	 *       |
	 *       2
	 *       |
	 *      KANT
	 */
	if (Math.abs(dr) == 1 && Math.abs(dc) == 1) {

	    /*
	     * Motståndaren måste stå direkt framför spelaren.
	     */
	    if (Math.abs(oppR - fromR) +
		Math.abs(oppC - fromC) != 1) {
		return false;
	    }

	    /*
	     * Målrutan måste ligga direkt bredvid motståndaren.
	     */
	    if (Math.abs(toR - oppR) +
		Math.abs(toC - oppC) != 1) {
		return false;
	    }

	    /*
	     * Vägen från spelaren till motståndaren
	     * måste vara fri.
	     */
	    if (isBlocked(s, fromR, fromC, oppR, oppC)){
		return false;
	    }


	    /*
	     * Beräkna rutan direkt bakom motståndaren.
	     *
	     * Om spelaren står ovanför motståndaren blir "bakom"
	     * en ruta längre ned.
	     *
	     * Om spelaren står till vänster blir "bakom"
	     * en ruta längre åt höger osv.
	     */
	    int behindR = oppR + (oppR - fromR);
	    int behindC = oppC + (oppC - fromC);


	    /*
	     * FALL 1:
	     *
	     * Det finns ingen ruta bakom motståndaren.
	     *
	     * Det betyder att motståndaren står vid brädets kant.
	     *
	     * Då får vi gå diagonalt.
	     */
	    if (!inside(s, behindR, behindC)) {
		// Kontrollera att den diagonala vägen är fri
		return !isBlocked(s,
				  oppR, oppC,
				  toR, toC);
	    }


	    /*
	     * FALL 2:
	     *
	     * Det finns en ruta bakom motståndaren.
	     *
	     * Då får vi gå diagonalt endast om en vägg
	     * blockerar hoppet rakt fram.
	     */
	    if (isBlocked(s,
			  oppR, oppC,
			  behindR, behindC)) {
		// Kontrollera den diagonala vägen
		return !isBlocked(s,
				  oppR, oppC,
				  toR, toC);
	    }


	    /*
	     * Det finns en fri ruta bakom motståndaren.
	     *
	     * Då ska spelaren hoppa rakt över istället.
	     * Ett diagonalt drag är alltså inte tillåtet.
	     */
	    return false;
	}


	/*
	 * Alla andra förflyttningar är ogiltiga.
	 */
	return false;
    }

    


    /**
     * Utför ett giltigt drag och returnerar ett nytt BoardState.
     * Om draget är ogiltigt returneras det gamla BoardState.
     */
    public static BoardState applyMove(BoardState s, int player,
                                       int toR, int toC) {

        if (!isValidMove(s, player, toR, toC))
            return s;

        int[][] newCells = new int[s.size][s.size];

        for (int i = 0; i < s.size; i++) {
            System.arraycopy(
			     s.cells[i],
			     0,
			     newCells[i],
			     0,
			     s.size
			     );
        }

        // Ta bort spelaren från sin gamla position
        if (player == 1) {
            newCells[s.p1r][s.p1c] = 0;
        } else {
            newCells[s.p2r][s.p2c] = 0;
        }

        // Placera spelaren på den nya positionen
        newCells[toR][toC] = player;

        if (player == 1) {
            return s.copyWith(
			      newCells,
			      null,
			      null,
			      toR,
			      toC,
			      null,
			      null,
			      null,
			      null
			      );
        } else {
            return s.copyWith(
			      newCells,
			      null,
			      null,
			      null,
			      null,
			      toR,
			      toC,
			      null,
			      null
			      );
        }
    }


    /**
     * Kollar om en vägg kan placeras.
     *
     * En vägg består av två segment.
     *
     * Tillåtna begränsningar:
     * - väggen måste ligga på brädet
     * - den får inte överlappa en befintlig vägg
     * - den får inte korsa en befintlig vägg
     *
     * Parallella väggar får ligga intill varandra.
     */
    public static boolean canPlaceWall(BoardState s,
                                       int i, int j,
                                       boolean vertical) {

        // En vägg består av två segment.
        if (i < 0 || i >= s.size - 1 ||
            j < 0 || j >= s.size - 1) {
            return false;
        }


        if (vertical) {

            /*
             * Vertikal vägg:
             *
             * vWalls[i][j]
             * vWalls[i+1][j]
             */

            // Överlappning
            if (s.vWalls[i][j] ||
                s.vWalls[i + 1][j]) {
                return false;
            }

            /*
             * Korsning med en horisontell vägg.
             *
             * En full horisontell vägg på samma plats består av:
             *
             * hWalls[i][j]
             * hWalls[i][j+1]
             */
            if (s.hWalls[i][j] &&
                s.hWalls[i][j + 1]) {
                return false;
            }

            return true;

        } else {

            /*
             * Horisontell vägg:
             *
             * hWalls[i][j]
             * hWalls[i][j+1]
             */

            // Överlappning
            if (s.hWalls[i][j] ||
                s.hWalls[i][j + 1]) {
                return false;
            }

            /*
             * Korsning med en vertikal vägg.
             *
             * En full vertikal vägg på samma plats består av:
             *
             * vWalls[i][j]
             * vWalls[i+1][j]
             */
            if (s.vWalls[i][j] &&
                s.vWalls[i + 1][j]) {
                return false;
            }

            return true;
        }
    }


    /**
     * Lägger till en vägg om draget är tillåtet.
     *
     * Kontrollerar:
     * - att spelaren har en vägg kvar
     * - att väggen kan placeras
     * - att båda spelarna fortfarande har en möjlig väg till målet
     */
    public static BoardState applyWall(BoardState s,
                                       int player,
                                       int i, int j,
                                       boolean vertical) {

        if (player != 1 && player != 2)
            return s;

        /*
         * Spelaren måste ha minst en vägg kvar.
         */
        int wallsLeft =
	    (player == 1)
	    ? s.p1WallsLeft
	    : s.p2WallsLeft;

        if (wallsLeft <= 0)
            return s;


        /*
         * Kontrollera själva väggplaceringen.
         */
        if (!canPlaceWall(s, i, j, vertical))
            return s;


        /*
         * Kopiera vägg-arrayer.
         */
        boolean[][] newH =
	    new boolean[s.size - 1][s.size];

        boolean[][] newV =
	    new boolean[s.size][s.size - 1];

        for (int r = 0; r < s.size - 1; r++) {
            System.arraycopy(
			     s.hWalls[r],
			     0,
			     newH[r],
			     0,
			     s.size
			     );
        }

        for (int r = 0; r < s.size; r++) {
            System.arraycopy(
			     s.vWalls[r],
			     0,
			     newV[r],
			     0,
			     s.size - 1
			     );
        }


        /*
         * Lägg till de två segmenten.
         */
        if (vertical) {

            newV[i][j] = true;
            newV[i + 1][j] = true;

        } else {

            newH[i][j] = true;
            newH[i][j + 1] = true;
        }


        /*
         * Förbruka en vägg.
         */
        Integer p1Walls = null;
        Integer p2Walls = null;

        if (player == 1) {
            p1Walls = s.p1WallsLeft - 1;
        } else {
            p2Walls = s.p2WallsLeft - 1;
        }


        /*
         * Skapa ett tillfälligt bräde med väggen.
         */
        BoardState candidate =
	    s.copyWith(
		       null,
		       newH,
		       newV,
		       null,
		       null,
		       null,
		       null,
		       p1Walls,
		       p2Walls
		       );


        /*
         * Det måste fortfarande finnas minst en väg
         * till mållinjen för båda spelarna.
         */
        if (!pathExists(candidate, 1) ||
            !pathExists(candidate, 2)) {

            return s;
        }

        return candidate;
    }


    /**
     * Kontrollerar om en rörelse mellan två intilliggande
     * rutor blockeras av en vägg.
     */
    private static boolean isBlocked(BoardState s,
                                     int r1, int c1,
                                     int r2, int c2) {

        if (r1 == r2) {

            // Rörelse vänster/höger
            int minC = Math.min(c1, c2);

            return s.vWalls[r1][minC];

        } else if (c1 == c2) {

            // Rörelse upp/ner
            int minR = Math.min(r1, r2);
	    
            return s.hWalls[minR][c1];
        }

        /*
         * Diagonala rörelser kontrolleras genom
         * de två separata stegen.
         */
        return false;
    }


    /**
     * Kontrollerar om en ruta ligger på brädet.
     */
    private static boolean inside(BoardState s, int r, int c) {
        return r >= 0 &&
	    r < s.size &&
	    c >= 0 &&
	    c < s.size;
    }


    /**
     * Returnerar alla rutor som spelaren kan flytta till.
     *
     * Används bland annat av pathExists().
     */
    private static List<int[]> possibleMoves(BoardState s,
                                             int player) {

        List<int[]> result = new ArrayList<>();

        int fromR = (player == 1) ? s.p1r : s.p2r;
        int fromC = (player == 1) ? s.p1c : s.p2c;

        /*
         * Brädet innehåller motståndaren, så vi använder
         * isValidMove() för att få exakt samma rörelseregler
         * som vid ett riktigt drag.
         *
         * Vi provar alla rutor på brädet.
         */
        for (int r = 0; r < s.size; r++) {
            for (int c = 0; c < s.size; c++) {

                if (r == fromR && c == fromC)
                    continue;

                if (isValidMove(s, player, r, c)) {
                    result.add(new int[]{r, c});
                }
            }
        }

        return result;
    }


    /**
     * Kontrollerar om spelaren fortfarande kan nå sin mållinje.
     *
     * BFS används.
     *
     * Till skillnad från den tidigare versionen använder denna
     * kontroll samma rörelseregler som det riktiga spelet:
     * - vanliga steg
     * - hopp över motståndaren
     * - diagonala drag.
     */
    private static boolean pathExists(BoardState s, int player) {

        int startR =
	    (player == 1) ? s.p1r : s.p2r;

        int startC =
	    (player == 1) ? s.p1c : s.p2c;

        int targetRow =
	    (player == 1)
	    ? s.size - 1
	    : 0;


        /*
         * Vi behöver inte lagra hela BoardState för varje
         * BFS-position. För motståndaren är positionen konstant.
         *
         * Därför används en egen BFS som testar möjliga drag
         * från varje undersökt position.
         */

        boolean[][] visited =
	    new boolean[s.size][s.size];

        ArrayDeque<int[]> queue =
	    new ArrayDeque<>();

        queue.add(new int[]{startR, startC});
        visited[startR][startC] = true;


        while (!queue.isEmpty()) {

            int[] current = queue.removeFirst();

            int r = current[0];
            int c = current[1];


            // Målraden är nådd
            if (r == targetRow)
                return true;


            /*
             * Prova alla möjliga destinationer från denna position.
             *
             * Eftersom isValidMove() utgår från spelarens verkliga
             * position i BoardState behöver vi skapa ett temporärt
             * BoardState med spelarens position på (r,c).
             */
            BoardState temp;

            if (player == 1) {

                temp = s.copyWith(
				  null, null, null,
				  r, c,
				  null, null,
				  null, null
				  );

            } else {

                temp = s.copyWith(
				  null, null, null,
				  null, null,
				  r, c,
				  null, null
				  );
            }


            List<int[]> moves =
		possibleMoves(temp, player);

            for (int[] move : moves) {

                int nr = move[0];
                int nc = move[1];

                if (visited[nr][nc])
                    continue;

                /*
                 * Motståndaren får inte vara en destination.
                 *
                 * isValidMove() kontrollerar redan detta,
                 * men kontrollen är tydlig även här.
                 */
                if (s.cells[nr][nc] != 0)
                    continue;

                visited[nr][nc] = true;

                queue.addLast(
			      new int[]{nr, nc}
			      );
            }
        }

        return false;
    }


    /**
     * Kollar om någon spelare har vunnit.
     *
     * Spelare 1 startar längst upp och ska nå sista raden.
     * Spelare 2 startar längst ner och ska nå första raden.
     */
    public static boolean hasWinner(BoardState s) {

        if (s.p1r == s.size - 1)
            return true;

        if (s.p2r == 0)
            return true;

        return false;
    }
}
