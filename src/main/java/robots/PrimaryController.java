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

    @FXML private ChoiceBox<String> eventSelect;
    @FXML private ComboBox<Integer> teamSelect;
    @FXML private ChoiceBox<Integer> matchSelect;

    //for mainPane.getChildren
    private ObservableList<Node> pane;
    
    private List<Long[]> parsedData;

    private Set<Integer> uniqueTeams;
    
    private boolean selectingValue = false;
    private boolean filteringItems = false;

    private final List<Integer> allTeams = new ArrayList<>();

    @FXML
    public void initialize() throws Exception{
        mainPane.setOnMousePressed(this::handleMouseClicked);
        mainPane.setOnMouseMoved(this::handleMouseMoved);
        mainPane.setOnKeyPressed(this::handleKeyPressed);
        mainPane.setFocusTraversable(true);
        Platform.runLater(() -> mainPane.requestFocus());
        pane = (mainPane.getContent() instanceof Pane contentPane) ? contentPane.getChildren() : FXCollections.emptyObservableList();

        //makes the event handlers for the Teams dropdown
        makeTeamsDropdown();
        readSheet();
    }

    public void readSheet() throws Exception {
        // //What spreadsheet is it
        // String spreadsheetId = "1xod7Wj9FFQRX0Z-f6jAxXQtuJ7f44_JvGyysJSCWokM";
        // //Where in the spreadsheet are we looking at
        // List<String> columns = List.of("TestSheet!A:A");

        // System.out.println("Doing");

        // //SET-UP
        // //Gets the credential from the JSON
        // GoogleCredentials credentials = getPath("credentials.json");
        // //Allows us to use Google Sheets
        // Sheets sheets = getSheets(credentials);
        // //Gets the cells in the range as a ValueRange
        // List<ValueRange> ranges = getRanges(sheets, spreadsheetId, columns);
        // List<List<Object>> col0 = ranges.get(0).getValues();
        
        //For temp use
        ObjectMapper mapper = new ObjectMapper();
        List<List<Object>> col0 = mapper.readValue( new File("src\\main\\java\\robots\\file.txt"), new TypeReference<List<List<Object>>>(){});
        List<ValueRange> ranges = List.of(new ValueRange().setValues(col0));
        //For temp use

        parsedData = new ArrayList<Long[]>();
        
        int[] parser = new int[] {0, 3,2,3,1,1,2,1,1,2,1,1,2,1,2,1,1,2,1,1,2,1,2,2,1,8};
        for(int k=1; k<ranges.get(0).getValues().size(); k++){
            String[] data = ranges.get(0).getValues().get(k).get(0).toString().split("\\|");
            Long[] currParsedData = new Long[parser.length-1];
            int j=0;
            for(int i = 0; i<parser.length-1; i++){
                currParsedData[i] = Long.parseLong(data[0].substring(j, j+parser[i+1]),36);
                j+=parser[i+1];
            }
            parsedData.add(currParsedData);
        }

        //Get unique team numbers
        uniqueTeams = new TreeSet<Integer>();
        for (Long[] currParsedData : parsedData) {
            //Safe convert to int... could use (int)currParsedData[2]
            uniqueTeams.add(Math.toIntExact(currParsedData[2]));
        }
        updateTeamsDropdown();
    }


    
    public void handleMouseClicked(MouseEvent event) {}
    public void handleMouseMoved(MouseEvent event) {}
    public void handleKeyPressed(KeyEvent event) {}

    public GoogleCredentials getPath(String path) throws Exception{
        Path credPath = Path.of(path);
        if (!Files.exists(credPath)) {
            throw new IllegalStateException("credentials.json not found at: " + credPath.toAbsolutePath());
        }

        GoogleCredentials credentials;
        try (InputStream in = Files.newInputStream(credPath)) {
            credentials = GoogleCredentials.fromStream(in)
                    .createScoped(List.of(SheetsScopes.SPREADSHEETS));
        }
        return credentials;
    }
    private Sheets getSheets(GoogleCredentials credentials) {
        return new Sheets.Builder(
            new NetHttpTransport(),
            GsonFactory.getDefaultInstance(),
            new HttpCredentialsAdapter(credentials))
            //Just the name of who's pulling the request
            .setApplicationName("VSCodeJavaSheets")
            .build();
    }

    public ValueRange getRange(Sheets sheets, String spreadsheetId, String range) throws Exception{
        return sheets.spreadsheets().values().get(spreadsheetId, range).execute();
    }
    public List<ValueRange> getRanges(Sheets sheets, String spreadsheetId, List<String> range) throws Exception{
        return sheets.spreadsheets().values().batchGet(spreadsheetId).setRanges(range).execute().getValueRanges();
    }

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

    public void updateTeamsDropdown(){
        allTeams.clear();
        allTeams.addAll(uniqueTeams);

        filteringItems = true;
        try {
            teamSelect.getItems().setAll(allTeams);
        } finally {
            filteringItems = false;
        }
    }

    private void makeTeamsDropdown() {
        teamSelect.setEditable(true);
        //Converts the team numbers to string, and the inupt string to a team number
        teamSelect.setConverter(new javafx.util.StringConverter<>() {
            @Override public String toString(Integer value) { return value == null ? "" : String.valueOf(value); }
            @Override public Integer fromString(String text) {
                if (text == null || text.isBlank()) {
                    return null;
                }
                try {
                    return Integer.valueOf(text.trim());
                } catch (NumberFormatException e) {
                    return teamSelect.getValue();
                }
            }
        });

        TextField editor = teamSelect.getEditor();
        editor.textProperty().addListener((obs, oldText, query) -> {
            if (selectingValue || filteringItems) { return; }
            String searchedTeam = query == null ? "" : query.trim();
            int caret = editor.getCaretPosition();

            List<Integer> suggestedSearchTeams = searchedTeam.isEmpty()
                ? allTeams
                : allTeams.stream()
                    .filter(team -> String.valueOf(team).contains(searchedTeam))
                    .toList();

            filteringItems = true;
            try { teamSelect.getItems().setAll(suggestedSearchTeams); }
            finally {
                Platform.runLater(() -> {
                    try {
                        if (!searchedTeam.equals(editor.getText())) {
                            editor.setText(searchedTeam);
                            editor.positionCaret(Math.max(0, Math.min(caret + 1, searchedTeam.length())));
                        }
                        if (!suggestedSearchTeams.isEmpty() && editor.isFocused() && !teamSelect.isShowing()) { teamSelect.show(); }
                    } finally { filteringItems = false; }
                });
            }
        });

        teamSelect.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null || filteringItems) { return; }
            selectingValue = true;
            try {
                teamSelect.getItems().setAll(allTeams);
                teamSelect.getSelectionModel().select(newVal);
                teamSelect.hide();
            } finally {
                String textVal = String.valueOf(newVal);
                Platform.runLater(() -> {
                    try {
                        editor.setText(textVal);
                        editor.deselect();
                        editor.positionCaret(textVal.length());
                        if (teamSelect.getParent() != null) {
                            teamSelect.getParent().requestFocus();
                        }
                    } finally { selectingValue = false; }
                });
            }
        });
    }
}