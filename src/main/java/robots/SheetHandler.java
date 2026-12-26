package robots;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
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
    
    private List<Long[]> parsedData;
    private Set<Integer> uniqueTeams;

    public SheetHandler(String event) throws Exception{
        readSheet(event);
    }

    public void readSheet(String event) throws Exception {
        if(event==null){return;}
        //What spreadsheet is it
        String spreadsheetId = "1xod7Wj9FFQRX0Z-f6jAxXQtuJ7f44_JvGyysJSCWokM";
        //Where in the spreadsheet are we looking at
        List<String> columns = List.of();
        if(event.equals("Fake data 1")){ columns = List.of("Fake data 1!A:A"); }
        if(event.equals("TVR")){ columns = List.of("TVR Scouting!A:A"); }
        if(event.equals("Ruckus")){ columns = List.of("Ruckus Scouting!A:A"); }

        //SET-UP
        //Gets the credential from the JSON
        GoogleCredentials credentials = getPath("credentials.json");
        //Allows us to use Google Sheets
        Sheets sheets = getSheets(credentials);
        //Gets the cells in the range as a ValueRange
        List<ValueRange> ranges = getRanges(sheets, spreadsheetId, columns);
        List<List<Object>> rows = ranges.get(0).getValues();
        
        // //For temp use
        // ObjectMapper mapper = new ObjectMapper();
        // List<List<Object>> col0 = mapper.readValue( new File("src\\main\\java\\robots\\file.txt"), new TypeReference<List<List<Object>>>(){});
        // List<ValueRange> ranges = List.of(new ValueRange().setValues(col0));
        // //For temp use

        parsedData = new ArrayList<Long[]>();
        
        int[] parser = new int[] {0, 3,2,3,1,1,2,1,1,2,1,1,2,1,2,1,1,2,1,1,2,1,2,2,1,8};
        int expectedLength = 0;
        for (int len : parser) {
            expectedLength += len;
        }
        for(int k=1; k<rows.size(); k++){
            List<Object> row = rows.get(k);
            String[] data = rows.get(k).get(0).toString().split("\\|");
            if (row == null || row.isEmpty() || row.get(0) == null || data[0].length() != expectedLength) { continue; }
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
    }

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

    public ValueRange getRange(Sheets sheets, String spreadsheetId, String range) throws Exception{ return sheets.spreadsheets().values().get(spreadsheetId, range).execute(); }
    public List<ValueRange> getRanges(Sheets sheets, String spreadsheetId, List<String> range) throws Exception{ return sheets.spreadsheets().values().batchGet(spreadsheetId).setRanges(range).execute().getValueRanges(); }

    public List<Long[]> getParsedData(){ return parsedData; }
    
    public Set<Integer> getUniqueTeams(){ return uniqueTeams; }
}
