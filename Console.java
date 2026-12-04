import java.util.Scanner;

/**
 * Classe base para entrada/saída via terminal.
 * Padrão reaproveitado do projeto "Banco".
 */
public class Console {
    protected static final Scanner SC = new Scanner(System.in);

    protected static String lerTexto(String msg) {
        System.out.print(msg);
        return SC.nextLine();
    }

    protected static int lerInt(String msg) {
        System.out.print(msg);
        try { return Integer.parseInt(SC.nextLine()); }
        catch (Exception e) { return -1; }
    }

    protected static double lerDouble(String msg) {
        System.out.print(msg);
        try { return Double.parseDouble(SC.nextLine().replace(",", ".")); }
        catch (Exception e) { return -1; }
    }
}
