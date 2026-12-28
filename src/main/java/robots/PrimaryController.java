package robots;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.chart.BubbleChart;
import javafx.scene.chart.XYChart.Data;
import javafx.scene.chart.XYChart.Series;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ScrollPane;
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
    @FXML private BubbleChart<Integer, Integer> shotPlaces;

    private SearchableDropdown<String> eventDropdown;
    private SearchableDropdown<Integer> teamDropdown;
    private SearchableDropdown<Integer> matchDropdown;

    //for mainPane.getChildren
    private ObservableList<Node> pane;
    
    private String currentEvent = null;
    private Integer currentScoutingTeam = null;
    private Integer currentScoutingMatch = null;

    private String[] events = new String[] {"Fake data 1", "TVR", "Ruckus"};
    
    private Set<Integer> matchesForTeam;
    
    private List<Scout> allScouts = List.of();
    private List<Scout> teamScouts = new ArrayList<>();
    
    private SheetHandler sheet;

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
            // clear the old event's data while loading
            allScouts = List.of();
            teamDropdown.setItems(List.of(), null);
            currentScoutingTeam = null;
            updateMatchesDropdown();

            Task<SheetHandler> task = new Task<>() {
                @Override protected SheetHandler call() throws Exception {
                    return new SheetHandler(event);
                }
            };
            task.setOnSucceeded(e -> {
                if (!event.equals(currentEvent)) return; // you've since picked another
                sheet = task.getValue();
                allScouts = sheet.getScouts();
                updateTeamsDropdown();
            });
            task.setOnFailed(e -> task.getException().printStackTrace());

            Thread thread = new Thread(task);
            thread.setDaemon(true); // won't keep the app open after closing
            thread.start();
        });
        teamDropdown = new SearchableDropdown<Integer>(teamSelect, this::parseInt, team -> {
            currentScoutingTeam = team;
            updateMatchesDropdown();
        });
        matchDropdown = new SearchableDropdown<Integer>(matchSelect, this::parseInt, match -> {
            // render match data on mainPane
        });
        
        eventDropdown.setItems(List.of(events), currentEvent);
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
        teamDropdown.setItems(sheet.getUniqueTeams(), sheet.getUniqueTeams().stream().findFirst().orElse(null));
        currentScoutingTeam = teamDropdown.getCurrentValue();
        updateMatchesDropdown();
    }

    public void updateMatchesDropdown() {
        matchesForTeam = new TreeSet<>();
        teamScouts = new ArrayList<>();
        for (Scout scout : allScouts) {
            if (currentScoutingTeam != null && scout.getTeam() == currentScoutingTeam) {
                matchesForTeam.add(scout.getMatch());
                teamScouts.add(scout);
            }
        }

        Integer previousMatch = matchDropdown.getCurrentValue() == null ? -1 : matchDropdown.getCurrentValue();
        matchDropdown.setItems(matchesForTeam, matchesForTeam.contains(previousMatch) ? previousMatch : matchesForTeam.stream().findFirst().orElse(null));
        currentScoutingMatch = matchDropdown.getCurrentValue();

        makeData();
    }

    public void makeData(){
        shotPlaces.getData().clear();
        Map<Integer, Integer> best = new HashMap<>();
        for (Scout scout : teamScouts) {
            var match = scout.auto();
            Map<Integer, Integer> counts = new HashMap<>();
            for (int i = 0; i < match.size(); i += 2) counts.merge(match.get(i)[0], 1, Integer::sum);
            counts.forEach((place, num) -> best.merge(place, num, Math::max));
        }
        Series<Integer, Integer> series = new Series<>();
        best.forEach((place, num) -> series.getData().add(new Data<>(place % 12, -(place / 12), num / 3.0)));
        shotPlaces.getData().add(series);
    }

    private Integer parseInt(String s) {
        try { return Integer.valueOf(s.trim()); } 
        catch (NumberFormatException e) { return null; }
    }
}