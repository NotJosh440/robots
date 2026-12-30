package robots;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.sheets.v4.Sheets;
import com.google.api.services.sheets.v4.SheetsScopes;
import com.google.api.services.sheets.v4.model.ValueRange;
import com.google.auth.http.HttpCredentialsAdapter;
import com.google.auth.oauth2.GoogleCredentials;

public class SheetHandler {
    
    private final List<Scout> scouts = new ArrayList<Scout>();
    private final Set<Integer> uniqueTeams = new TreeSet<Integer>();

    public static final String[] EVENTS = new String[]{ "Fake data 1", "Fake data 2", "TVR", "Ruckus" }; // These should be the tab names of the Google Sheets getting collected.

    public SheetHandler(String event) {
        readSheet(event);
    }

    public void readSheet(String event) {
        if(event==null){return;}
        //What spreadsheet is it
        String spreadsheetId = "1xod7Wj9FFQRX0Z-f6jAxXQtuJ7f44_JvGyysJSCWokM";
        //Where in the spreadsheet are we looking at
        List<String> allRanges = List.of();
        boolean pass=false;
        allRanges = List.of(event + "!A:A"); pass=true;
        if(!pass){return;}

        //SET-UP
        //Gets the credential from the JSON
        GoogleCredentials credentials = getPath("credentials.json");
        //Allows us to use Google Sheets
        Sheets sheets = getSheets(credentials);
        //Gets the cells in the range as a ValueRange
        List<ValueRange> ranges = getRanges(sheets, spreadsheetId, allRanges);
        if(ranges == null){return;}
        List<List<Object>> rows = ranges.get(0).getValues();
        
        // //For temp use
        // ObjectMapper mapper = new ObjectMapper();
        // List<List<Object>> col0 = mapper.readValue( new File("src\\main\\java\\robots\\file.txt"), new TypeReference<List<List<Object>>>(){});
        // List<ValueRange> ranges = List.of(new ValueRange().setValues(col0));
        // //For temp use

        parseGeneralData(rows);
    }

    public GoogleCredentials getPath(String path) {
        Path credPath = Path.of(path);
        if (!Files.exists(credPath)) {
            throw new IllegalStateException("credentials.json not found at: " + credPath.toAbsolutePath());
        }

        GoogleCredentials credentials = null;
        try (InputStream in = Files.newInputStream(credPath)) {
            credentials = GoogleCredentials.fromStream(in)
                .createScoped(List.of(SheetsScopes.SPREADSHEETS));
        } catch (IOException e) {
            throw new UncheckedIOException("Could not find credential.json path: " + e.getMessage(), e);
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

    public void parseGeneralData(List<List<Object>> rows) {
        int[] widths = {3,2,3,1,1,2,1,1,2,1,1,2,1,2,1,1,2,1,1,2,1,2,2,1,8};
        int expectedLength = Arrays.stream(widths).sum();

        for (int k = 1; k < rows.size(); k++) {
            List<Object> row = rows.get(k);
            if (row == null || row.isEmpty() || row.get(0) == null) continue;
            String[] data = row.get(0).toString().split("\\|", -1);
            if (data.length < 7 || data[0].length() != expectedLength) continue;

            try {
                long[] general = new long[widths.length];
                for (int i = 0, j = 0; i < widths.length; j += widths[i], i++) {
                    general[i] = Long.parseLong(data[0].substring(j, j + widths[i]), 36);
                }
                List<List<Integer[]>> periods = new ArrayList<>();
                for (int section = 1; section < 6; section++) periods.add(parseShotData(data[section]));

                Scout scout = new Scout(general, periods);
                uniqueTeams.add(scout.getTeam());
                scouts.add(scout);
            } catch (NumberFormatException | ArithmeticException e) {
                System.err.println("Skipping bad row " + (k + 1) + ": " + e.getMessage());
            }
        }
    }

    public ArrayList<Integer[]> parseShotData(String data){
        ArrayList<Integer[]> finalData = new ArrayList<Integer[]>();
        //split 2,4,2,4,2,4...
        int j=0;
        for(int i=0; i<data.length()/6; i++){
            int place = Integer.parseInt(data.substring(j, j+2), 36);
            int time = Integer.parseInt(data.substring(j+2, j+6), 36);
            finalData.add(new Integer[]{place-1, time});
            j+=6;
        }
        return finalData;
    }

    //public ValueRange getRange(Sheets sheets, String spreadsheetId, String range) throws Exception{ return sheets.spreadsheets().values().get(spreadsheetId, range).execute(); }
    public List<ValueRange> getRanges(Sheets sheets, String spreadsheetId, List<String> range) { 
        try {
            return sheets.spreadsheets()
            .values()
            .batchGet(spreadsheetId)
            .setRanges(range)
            .execute()
            .getValueRanges(); 
        } catch (IOException e) {
            System.out.println("\nCould not find spreadsheet ID. Check Internet Connection or Authorization Key: " + e.getMessage());
        }
        return null;
    }
    
    public List<Scout> getScouts() { return scouts; }
    public Set<Integer> getUniqueTeams() { return uniqueTeams; }
}
