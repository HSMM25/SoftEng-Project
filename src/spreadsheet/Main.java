package spreadsheet;

import spreadsheet.application.SpreadsheetController;
import spreadsheet.ui.TextMenu;

import java.util.Scanner;

/**
 * Entry point. Builds the objects and connects them (the menu receives its controller
 * through the constructor), then starts the text menu.
 */
public class Main {
    public static void main(String[] args) {
        SpreadsheetController controller = new SpreadsheetController();
        TextMenu menu = new TextMenu(controller, new Scanner(System.in));
        menu.run();
    }
}
