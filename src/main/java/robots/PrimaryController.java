package robots;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.SheetsScopes;
import com.google.api.services.sheets.v4.model.ValueRange;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.GoogleCredentials;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

public class PrimaryController {

    @FXML private ScrollPane mainPane;
    @FXML private ScrollPane selectionPane;

    @FXML private ComboBox<String> eventSelect;
    @FXML private ComboBox<Integer> teamSelect;
    @FXML private ComboBox<Integer> matchSelect;

    private SearchableDropdown<String> eventDropdown;
    private SearchableDropdown<Integer> teamDropdown;
    private SearchableDropdown<Integer> matchDropdown;

    //for mainPane.getChildren
    private ObservableList<Node> pane;
    
    private String currentEvent = null;
    private Integer currentScoutingTeam = null;

    private String[] events = new String[] {"Fake data 1", "TVR", "Ruckus"};
    
    private Set<Integer> matchesForTeam;

    private SheetHandler sheet;
    private List<Long[]> parsedData;
    private Set<Integer> uniqueTeams;

    @FXML
    public void initialize() throws Exception{
        mainPane.setOnMousePressed(this::handleMouseClicked);
        mainPane.setOnMouseMoved(this::handleMouseMoved);
        mainPane.setOnKeyPressed(this::handleKeyPressed);
        mainPane.setFocusTraversable(true);
        Platform.runLater(() -> mainPane.requestFocus());
        pane = (mainPane.getContent() instanceof Pane contentPane) ? contentPane.getChildren() : FXCollections.emptyObservableList();
        
        //makes the event handlers for the Teams dropdown
        eventDropdown = new SearchableDropdown<String>(eventSelect, s -> s, event -> {
            currentEvent = event;
            try {
                sheet = new SheetHandler(event);
                uniqueTeams = sheet.getUniqueTeams();
                parsedData = sheet.getParsedData();
            }
            catch (Exception e) { e.printStackTrace(); }
            updateTeamsDropdown();
        });
        teamDropdown = new SearchableDropdown<Integer>(teamSelect, this::parsePositiveInt, team -> {
            currentScoutingTeam = team;
            updateMatchesDropdown();
        });
        matchDropdown = new SearchableDropdown<Integer>(matchSelect, this::parsePositiveInt, match -> {
            // render match data on mainPane
        });
        eventDropdown.setItems(List.of(events), currentEvent);
        sheet = new SheetHandler(currentEvent);
        // updateTeamsDropdown();
    }

    
    public void handleMouseClicked(MouseEvent event) {}
    public void handleMouseMoved(MouseEvent event) {}
    public void handleKeyPressed(KeyEvent event) {}

    
    public Text drawText(int x, int y, String text){return drawText(x,y,text,18,false,"Calibri");}
    public Text drawText(int x, int y, String text, double size){return drawText(x,y,text,size,false,"Calibri");}
    public Text drawText(int x, int y, String text, boolean isBold){return drawText(x,y,text,18,isBold,"Calibri");}
    public Text drawText(int x, int y, String text, double size, boolean isBold){return drawText(x,y,text,size,isBold,"Calibri");}
    public Text drawText(int x, int y, String text, double size, boolean isBold, Font font){return drawText(x, y, text, size, isBold, font.getName());}
    public Text drawText(int x, int y, String text, double size, boolean isBold, String font){
        Text textObj = new Text(x, y, text);
        textObj.setFont(Font.font(font, (isBold)?FontWeight.BOLD:FontWeight.NORMAL, size));
        pane.add(textObj);
        return textObj;
    }

    public void updateTeamsDropdown() {
        teamDropdown.setItems(sheet.getUniqueTeams(), currentScoutingTeam);
        updateMatchesDropdown();
    }

    public void updateMatchesDropdown() {
        matchesForTeam = new TreeSet<>();
        for (Long[] row : parsedData) {
            if (currentScoutingTeam != null && Math.toIntExact(row[2]) == currentScoutingTeam) {
                matchesForTeam.add(Math.toIntExact(row[1]));
            }
        }

        Integer previousMatch = matchDropdown.getCurrentValue();
        matchDropdown.setItems(matchesForTeam, previousMatch);
    }

    private Integer parsePositiveInt(String s) {
        try { return Integer.valueOf(s); } 
        catch (NumberFormatException e) { return null; }
    }
}