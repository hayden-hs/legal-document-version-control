import java.sql.SQLException;

public class TestDatabase {

	public static void main(String[] args) {
		String password = "1234";
        
        try {
            DatabaseManager db = new DatabaseManager(password);
            
            System.out.println("\n=== TEST 1: Upload ===");
            String testText = "This is a test contract.";
            byte[] content = testText.getBytes();
            db.uploadDocument("test.txt", "John",content,content.length);
            
            System.out.println("\n=== TEST 2: List Documents ===");
            db.listDocuments();
            
            System.out.println("\n=== TEST 3: Get Document ===");
            db.getDocument(1);
            
            System.out.println("\n=== TEST 4: Delete Document ===");
            db.deleteDocument(1);
            
            System.out.println("\n=== TEST 5: List After Delete ===");
            db.listDocuments();
            
            db.close();
            System.out.println("\n=== All Tests Completed! ===");
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
	}

}
