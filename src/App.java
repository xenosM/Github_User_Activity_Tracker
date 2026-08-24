import java.io.IOException;
import java.net.URI;
import java.net.http.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/* 
    To run this you need to write the command
    -> javac App.java -cp "../lib/*"
    -> java -cp ".:../lib/*" App
*/

public class App {
    public static void main(String[] args){
        String username,URL;       
        if(args.length<=0){
            username= "torvalds";
        }else{
            username = args[0];
        }

        // *Calling the API
        URL =  "https://api.github.com/users/"+username+"/events";
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
            .uri(URI.create(URL))
            .header("Accept", "application/json")
            .header("User-Agent", "Java-CLI-App")
            .GET()
            .build();
        try{
            HttpResponse<String>  response = client.send(request, HttpResponse.BodyHandlers.ofString());
            switch (response.statusCode()) {
                case 200:
                    String body = response.body();
                    displayActivities(body);
                    break;
                case 404:
                    System.err.println("Error Username not found");
                    return;
                case 503:
                    System.err.println("Service Unavailable");
                    return;
                default:
                    System.err.println("Error: "+ response.statusCode());
            }
            
        }
        catch(IOException e){
            System.err.println("Network or I/O error occurred: " + e.getMessage());
        }
        catch(InterruptedException e){
            System.err.println("Request was interrupted: " + e.getMessage());
        }
    }
    private static void displayActivities(String body) throws com.fasterxml.jackson.core.JsonProcessingException{
        //*Reading the body as JSON
        ObjectMapper mapper = new ObjectMapper();
        //*Creates a json node with the data from retrieved from the body
        JsonNode events = mapper.readTree(body);

        if(events.isEmpty()){
            System.out.println("No recent activities found for this user");
            return;
        }
        
        System.out.println("Output:");
        for(JsonNode event: events){
            String type = event.get("type").asText();
            String repoName = event.get("repo").get("name").asText();
            JsonNode payload = event.get("payload");

            switch(type){
                case "PushEvent": 
                    // int commitCount = payload.has("commits") ? payload.get("commits").size() : 0;
                    System.out.println("- User has pushed a commit to "+ repoName);
                    break;
                case "IssuesEvent": 
                    String action = payload.get("action").asText();
                    System.out.println("- User has "+action+" an issue in " +repoName);
                    break;
                case "WatchEvent": 
                    System.out.println("- User has starred "+ repoName);
                    break;
                case "CreateEvent": 
                    String refType = payload.get("ref_type").asText();
                    System.out.println("- User has created "+ refType+" in "+repoName);
                    break;
                case "ForkEvent": 
                    System.out.println("- User has forked "+repoName);
                    break;
                default:
                    System.out.println("- User has done something in "+repoName );
            }
        }



    }
    
}
