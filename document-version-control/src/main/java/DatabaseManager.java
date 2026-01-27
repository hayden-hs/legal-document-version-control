import java.sql.Connection;          // 데이터베이스 연결 객체
import java.sql.DriverManager;       // 연결을 만드는 클래스
import java.sql.SQLException;        // SQL 관련 예외
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Collections;
import java.util.List;


public class DatabaseManager {

	    private Connection connection;
	    
	    public DatabaseManager(String password) throws SQLException {
	    	String url = "jdbc:mysql://localhost:3306/documentdb";
	    	String user = "root";
	    	
	    	this.connection = DriverManager.getConnection(url, user, password);
	    	System.out.println("DatabaseManaber initialized. Connection established.");
	    }
	    	
	     public void close() {
	            // 데이터베이스 연결해서 필드에 저장
	        try {
	        	if(connection != null && !connection.isClosed()) {
	        		connection.close();
	        		System.out.println("Database connection close.");
	        	}
	        } catch (SQLException e) {
	        	e.printStackTrace();
	        }
	     }
	     
	     private int getLatestVersion(String filename) throws SQLException {
	    	String sql = "SELECT MAX(version) FROM documents WHERE filename = ? ";
	    	
	    	try (PreparedStatement pstmt = connection.prepareStatement(sql)){
	    		pstmt.setString(1, filename);
	    		
		    	try(ResultSet rs = pstmt.executeQuery()){
		    		if (rs.next()) {
		    			int maxVersion = rs.getInt(1);
					if (rs.wasNull()) {  
				        return 0;
				    }
				    return maxVersion;
				}
				return 0;	
		    	}
	    	}
	    }
	     
	     public void uploadDocument(String filename, String author, byte[] content, long fileSize) throws SQLException {
	    	 int currentVersion = getLatestVersion(filename);   	 
	    	 int newVersion = currentVersion + 1;
	    	 
	    	 String insertSQL = "Insert Into documents(filename, version, author, upload_date, file_content, file_size) " +
	 				"Values (?,?,?,Now(),?,?)";
	    	 	try(PreparedStatement pstmt = connection.prepareStatement(insertSQL)){
	 				pstmt.setString(1, filename);
	 				pstmt.setInt(2, newVersion);
	 				pstmt.setString(3, author);
	 				pstmt.setBytes(4, content);
	 				pstmt.setLong(5, fileSize);
	 				pstmt.executeUpdate();
	 				
	 			    System.out.println("Document uploaded: " + filename + " version " + newVersion);


	 			     
	 			}
	 		}
	     
	     public void listDocuments() throws SQLException {
	    	    

	    	  	String selectSQL = "SELECT id, filename, version, author, upload_date, file_size FROM documents";
	    	   
	    	 	try(PreparedStatement pstmt = connection.prepareStatement(selectSQL)){
	    	 			
	    	 				ResultSet rs = pstmt.executeQuery();
	    	 					    	 				
	    	 		        System.out.println("=== Document List ===");
	    		    	 	while (rs.next()) {
	    		    	 		int id = rs.getInt("id");
	    		    	 		String filename = rs.getString("filename");
	    		    	 		int version = rs.getInt("version");
	    		    	 		String author = rs.getString("author");
	    		    	 		String uploadDate = rs.getString("upload_date");
	    		    	 		long fileSize = rs.getLong("file_size");	    		    	 	
	    		    	 		
	    		    	 		System.out.println("ID: " + id + 
	                                ", File: " + filename + 
	                                ", Version: " + version + 
	                                ", Author: " + author + 
	                                ", Date: " + uploadDate + 
	                                ", Size: " + fileSize + " bytes");
	    		    	 	}	
	    		            System.out.println("===================");
							
				} 
	    }
	     
	      public void getDocument(int id) throws SQLException {

	    	 	String sql = "SELECT id, filename, version, author, upload_date, file_content, file_size FROM documents WHERE id = ?";
	    	   
	    	 	try(PreparedStatement pstmt = connection.prepareStatement(sql)){
	    	 		
	    	 		pstmt.setInt(1, id);
	    	 		ResultSet rs = pstmt.executeQuery();
	    	 		
	    	 		if (rs.next()){
	    	 			String filename = rs.getString("filename");
	    	 			int version = rs.getInt("version");
	    	 			String author = rs.getString("author");
	    	 			String uploadDate = rs.getString("upload_date");
	    	 			long fileSize = rs.getLong("file_size");
	    	 			byte[] content = rs.getBytes("file_content");
	    	 		
	    	 			System.out.println("=== Document Details ===");
	    	 			
	    	 			System.out.println("ID: " + id + 
	    	 					", File: " + filename + 
	    	 					", Version: " + version + 
	    	 					", Author: " + author + 
	    	 					", Date: " + uploadDate + 
	    	 					", Size: " + fileSize + " bytes");
	    	 			System.out.println("Content length: " + content.length + " bytes");
	    	            System.out.println("===================");
	    	 		}	else {
	    	 			System.out.println("Document with ID " + id + " not found.");
		    	 		}
	    	 		}	
		            
					
		} 
	      
	      public boolean deleteDocument(int id) throws SQLException {
	    	    
	    	 	String sql = "DELETE FROM documents WHERE id = ?";
	    	  
	    	 	try(PreparedStatement pstmt = connection.prepareStatement(sql)){
	    	 		
	    	 		pstmt.setInt(1, id);
	    	 		int rowsAffected = pstmt.executeUpdate();
	    	 			    	 			 				
	    	 		if (rowsAffected > 0) {
	    	 		    System.out.println("Document with ID " + id + " deleted successfully.");
	    	 		} else {
	    	 		    System.out.println("Document with ID " + id + " not found.");
	    	 		}	 
	    	 		return rowsAffected > 0;
	 			} 	    	    
	    	}
	      
	      
	      public String getDocumentListAsString() throws SQLException {
	    	    StringBuilder result = new StringBuilder();
	    	    
	    	    String selectSQL = "SELECT id, filename, version, author, upload_date, file_size FROM documents";
	    	    
	    	    try (PreparedStatement pstmt = connection.prepareStatement(selectSQL)) {
	    	        ResultSet rs = pstmt.executeQuery();
	    	        
	    	        // 각 행을 | 구분자로 연결
	    	        while (rs.next()) {
	    	            int id = rs.getInt("id");
	    	            String filename = rs.getString("filename");
	    	            int version = rs.getInt("version");
	    	            String author = rs.getString("author");
	    	            String uploadDate = rs.getString("upload_date");
	    	            long fileSize = rs.getLong("file_size");
	    	            
	    	            // 형식: id|filename|version|author|date|size
	    	            result.append(id).append("|")
	    	                  .append(filename).append("|")
	    	                  .append(version).append("|")
	    	                  .append(author).append("|")
	    	                  .append(uploadDate).append("|")
	    	                  .append(fileSize)
	    	                  .append("\n");  // 각 문서는 줄바꿈으로 구분
	    	        }
	    	    }
	    	    
	    	    return result.toString();
	    	}
	    	    
	      public  byte[] getDocumentContent(int id) throws SQLException {

	    	 	String sql = "SELECT id, filename, version, author, upload_date, file_content, file_size FROM documents WHERE id = ?";
	    	   
	    	 	try(PreparedStatement pstmt = connection.prepareStatement(sql)){
	    	 		
	    	 		pstmt.setInt(1, id);
	    	 		ResultSet rs = pstmt.executeQuery();
	    	 		
	    	 		if (rs.next()){
	    	 			byte[] content = rs.getBytes("file_content");
	    	 			return content;
	    	 		}	else {
	    	 			return null; 
		    	 		}
	    	 		}	
		            
					
		}
	      
	      /**
	       * 여러 문서의 크기 정보를 가져옴 (Statistics용)
	       */
	      public String getDocumentSizes(List<Integer> ids) throws SQLException {
	          if (ids == null || ids.isEmpty()) {
	              return "";
	          }
	          
	          StringBuilder result = new StringBuilder();
	          
	          // IN (?, ?, ...) 형식 만들기
	          String placeholders = String.join(",", Collections.nCopies(ids.size(), "?"));
	          String sql = "SELECT id, filename, version, file_size FROM documents WHERE id IN (" 
	                       + placeholders + ") ORDER BY id";
	          
	          try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
	              // ? 에 값 바인딩
	              for (int i = 0; i < ids.size(); i++) {
	                  pstmt.setInt(i + 1, ids.get(i));
	              }
	              
	              ResultSet rs = pstmt.executeQuery();
	              
	              while (rs.next()) {
	                  int id = rs.getInt("id");
	                  String filename = rs.getString("filename");
	                  int version = rs.getInt("version");
	                  long fileSize = rs.getLong("file_size");
	                  
	                  result.append(id).append("|")
	                        .append(filename).append("|")
	                        .append(version).append("|")
	                        .append(fileSize)
	                        .append("\n");
	              }
	          }
	          
	          return result.toString();
	      }
	    	    
	    	    
	    
}
	     
	     
	     
	
	 		   	
	    	
	    	
	  
	    
	   
	 
