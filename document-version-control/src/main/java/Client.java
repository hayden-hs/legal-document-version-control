import java.io.*;
import java.net.*;
import java.sql.SQLException;

public class Client {
    
    private Socket socket;
    private DataInputStream inputFromServer;
    private DataOutputStream outputToServer;
    
    // ===== 생성자: 서버 연결 =====
    public Client(String host, int port) throws IOException {
        // TODO: Socket 생성 및 스트림 설정
    	// 1. Socket 생성
        socket = new Socket(host, port);
        
        // 2. 입력 스트림 (서버로부터 받기)
        inputFromServer = new DataInputStream(socket.getInputStream());
        
        // 3. 출력 스트림 (서버에게 보내기)
        outputToServer = new DataOutputStream(socket.getOutputStream());
        
        System.out.println("Connected to server at " + host + ":" + port);
    }
    
    // ===== LIST 명령 =====
    public void listDocuments() throws IOException {
        // TODO: "LIST" 전송 → 응답 받기 → 출력
    	
    	// 1. "LIST" 명령어 보내기
        outputToServer.writeUTF("LIST");
        outputToServer.flush();
        
        // 2. 응답 받기
        String response = inputFromServer.readUTF();
        
        // 3. 파싱 및 출력
        String[] parts = response.split("\\|");
        if (parts[0].equals("SUCCESS")) {
            // 성공!
            String listData = parts[1];  // 나머지 데이터
            System.out.println("=== Document List ===");
            System.out.println(listData);
        } else {
            // 에러
            System.out.println("Error: " + parts[1]);
        }
    	
    }
    
    // ===== UPLOAD 명령 =====
    public void uploadDocument(String filename, String author, byte[] content) throws IOException {
        // TODO: "UPLOAD|filename|author|size" 전송 → 파일 데이터 전송 → 응답 받기
    	
    	// Step 1: 명령어 문자열 만들기
        // "UPLOAD|파일명|작성자|파일크기"
        String command = "UPLOAD|" + filename + "|" + author + "|" + content.length;
        
        // Step 2: 명령어 전송
        outputToServer.writeUTF(command);
        outputToServer.flush();
        
        // Step 3: 파일 데이터 전송
        outputToServer.write(content);  // byte[] 전송
        outputToServer.flush();
        
        // Step 4: 응답 받기
        String response = inputFromServer.readUTF();
        
        // Step 5: 응답 출력 (listDocuments와 똑같이)
        String[] parts = response.split("\\|");
        if (parts[0].equals("SUCCESS")) {
            System.out.println("Upload successful: " + parts[1]);
        } else {
            System.out.println("Error: " + parts[1]);
        }
    	
    	
    }
    
    // ===== GET 명령 =====
    public void getDocument(int id) throws IOException {
        // TODO: "GET|id" 전송 → 파일 크기 받기 → 파일 데이터 받기
    	
    	// Step 1: 명령어 전송
        String command = "GET|" +id;
        outputToServer.writeUTF(command);
        outputToServer.flush();
        
        // Step 2: 파일 크기 받기
        int fileSize = inputFromServer.readInt();  // ← int 받기!
        
        // Step 3: 파일 데이터 받기
        byte[] fileData = new byte[fileSize];
        inputFromServer.readFully(fileData);  // ← byte[] 받기!
        
        // Step 4: 결과 출력
        System.out.println("Downloaded file: " + fileSize + " bytes");
        // 또는 파일로 저장?
    }
    
    // ===== DELETE 명령 =====
    public void deleteDocument(int id) throws IOException {
        // TODO: "DELETE|id" 전송 → 응답 받기
    	// 1. 명령어 전송
    	String command = "DELETE|" +id;
        outputToServer.writeUTF(command);
        outputToServer.flush();
        
        // 2. 응답 받기
        String response = inputFromServer.readUTF();
        
        // 3. 파싱 및 출력
        String[] parts = response.split("\\|");
        if (parts[0].equals("SUCCESS")) {
            System.out.println("DELETE successful: " + parts[1]);
        } else {
            System.out.println("Error: " + parts[1]);
        }
    }
    
    // ===== 연결 종료 =====
    public void close() throws IOException {
        if (socket != null) socket.close();
    }
    
    // ===== main: 테스트용 =====
    public static void main(String[] args) {
        try {
            Client client = new Client("localhost", 8080);
            
            // TODO: 테스트 코드 작성
            System.out.println("=== List Documents ===");
            client.listDocuments();
            
            client.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}