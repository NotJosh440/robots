package robots;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Array;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.fasterxml.jackson.core.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.SheetsScopes;
import com.google.api.services.sheets.v4.model.BatchClearValuesResponse;
import com.google.api.services.sheets.v4.model.BatchGetValuesResponse;
import com.google.api.services.sheets.v4.model.ValueRange;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.GoogleCredentials;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

public class PrimaryController {

    @FXML
    private ScrollPane mainPane;
    @FXML
    private ScrollPane selectionPane;
    @FXML
    private static ChoiceBox<String> eventSelect;
    @FXML
    private static ChoiceBox<Integer> teamSelect;
    @FXML
    private static ChoiceBox<Integer> matchSelect;

    //for mainPane.getChildren
    private ObservableList<Node> pane;

    @FXML
    public void initialize() throws Exception{
        mainPane.setOnMousePressed(this::handleMouseClicked);
        mainPane.setOnMouseMoved(this::handleMouseMoved);
        mainPane.setOnKeyPressed(this::handleKeyPressed);
        mainPane.setFocusTraversable(true);
        Platform.runLater(() -> mainPane.requestFocus());
        pane = (mainPane.getContent() instanceof Pane contentPane) ? contentPane.getChildren() : FXCollections.emptyObservableList();;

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

        List<Long[]> parsedData = new ArrayList<Long[]>();
        
        for(int k=1; k<ranges.get(0).getValues().size(); k++){
            String[] data = ranges.get(0).getValues().get(k).get(0).toString().split("\\|");
            int[] parser = new int[] {0, 3,2,3,1,1,2,1,1,2,1,1,2,1,2,1,1,2,1,1,2,1,2,2,1,8};
            Long[] currParsedData = new Long[parser.length-1];
            int j=0;
            for(int i = 0; i<parser.length-1; i++){
                currParsedData[i] = Long.parseLong(data[0].substring(j, j+parser[i+1]),36);
                j+=parser[i+1];
            }
            parsedData.add(currParsedData);
        }

        //Get unique team numbers
        Set<Integer> teamNumbers = new TreeSet<Integer>();
        for (Long[] currParsedData : parsedData) {
            //Safe convert to int... could use (int)currParsedData[2]
            teamNumbers.add(Math.toIntExact(currParsedData[2]));
        }
        //add team numbers to teamSelect
        
        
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
}