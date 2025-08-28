package audio.streamer.util;

import java.io.File;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class AudioFiles {
	
	@Value("${audio.files.location}")
	private String filesLocation;
	
	public  List<String> getAllGenres(){
		
		Path parentDir = Paths.get(filesLocation); 

        try (Stream<Path> paths = Files.list(parentDir)) {
            List<String> childDirs = paths
                    .filter(Files::isDirectory) // only directories
                    .map(path -> path.getFileName().toString()) 
                    .toList();

          //  childDirs.forEach(System.out::println);

            return childDirs;

        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
	}
	/**
	 * this method return all the tracks per genre 
	 * @param genre
	 * @return
	 * @throws IOException
	 */
public List<String> getTracksBySingleGenre(String genre) throws IOException{
		
		
		Path parentPath = Paths.get(filesLocation + File.separator + genre); 
		
		return Files.list(parentPath)
		.filter(Files::isRegularFile)
		.map(path -> path.getFileName().toString())
		.toList();
		
}
	/**
	 * retrieves all the tracks per genre
	 * @return
	 * @throws IOException
	 */
	public Map<String, List<String>> getTracksByGenre() throws IOException{
		
		Path parentPath = Paths.get(filesLocation); 
		
		Map<String, List<String>> folderMap = new HashMap<>();

        try (DirectoryStream<Path> stream = Files.newDirectoryStream(parentPath)) {
            for (Path child : stream) {
                if (Files.isDirectory(child)) {
               
                    List<String> files = Files.list(child)
                            .filter(Files::isRegularFile)
                            .map(p -> p.getFileName().toString())
                            .toList();

                    folderMap.put(child.getFileName().toString(), files);
                }
            }
        }
    

        return folderMap;
		
	}
	
	public String getFilesLocation() {
		return filesLocation;
	}

}
