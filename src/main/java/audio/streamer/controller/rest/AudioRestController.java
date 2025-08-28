package audio.streamer.controller.rest;


import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import audio.streamer.util.AudioFiles;

@RestController
@RequestMapping("/audio")
public class AudioRestController {
	
	@Autowired
	public AudioFiles audioFiles;
	
	@GetMapping(value="/server-active")
	public String serverUp() {
		return "server is up";
	}
	/**
	 * this method returns all the genres available for streaming
	 * @return
	 */
	@GetMapping(value="/genres")
	public ResponseEntity<List<String>> getGenres(){
		
		List<String> genreList = audioFiles.getAllGenres();
		
		return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(genreList);
		
	}
	/**
	 * this method returns all the tracks available for streaming
	 * @return
	 * @throws IOException
	 */
	@GetMapping(value="/allTracks")
	public ResponseEntity<Map<String,List<String>>> getAllTracks() throws IOException{
		
		//List<String> genreList = audioFiles.getAllGenres();
		Map<String,List<String>> allFiles = audioFiles.getTracksByGenre();
		
		return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(allFiles);
		
	}
	/**
	 * returns all the tracks per genre
	 * @param genre - (specified genre, e.g rock or jazz)
	 * @return
	 * @throws IOException
	 */
	@GetMapping(value="/allGenreTracks/{genre}")
	public ResponseEntity<List<String>> getAllGenreTracks(@PathVariable(required=true)String genre) throws IOException {
		
		//List<String> genreList = audioFiles.getAllGenres();
		List<String> allFiles = audioFiles.getTracksBySingleGenre(genre);
		
		return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(allFiles);
		
	}
	/**
	 * this method streams the audio to the client (see webflux-stream-client for an example of correct usage )
	 * @param genre - which genre to stream
	 * @param filename - the track name to stream
	 * @return
	 * @throws IOException
	 */
	@GetMapping(value = "/stream/{genre}/{filename}", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public ResponseEntity<StreamingResponseBody> streamAudio(@PathVariable String genre, @PathVariable String filename) throws IOException {

		String filesLocation = audioFiles.getFilesLocation() + genre + "\\" + filename;
		Path audioPath = Paths.get(filesLocation.replace("/", "\\"));

		InputStream inputStream = Files.newInputStream(audioPath);

        StreamingResponseBody responseBody = outputStream -> {
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            inputStream.close();
        };

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                .body(responseBody);
    
	}

}
