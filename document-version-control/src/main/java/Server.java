import java.io.*;
import java.net.*;
import java.sql.SQLException;
import java.util.Date;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class Server extends JFrame implements Runnable {
    
    private static final long serialVersionUID = 1L;  // 추가!
    
    // ============================================
    // 필드 (Fields)
    // ============================================
    private JTextArea ta;
    private int clientNo = 0;
    private DatabaseManager db;
    
    
    // ============================================
    // 생성자 (Constructor)
    // ============================================
    public Server() {
        super("Document Version Control Server");
        
        // GUI 설정
        ta = new JTextArea(20, 50);
        this.add(new JScrollPane(ta));
        this.setSize(600, 400);
        
        // DatabaseManager 초기화
        try {
            db = new DatabaseManager("1234");
            ta.append("Database connected!\n");
        } catch (SQLException e) {
            ta.append("Database connection FAILED!\n");
            e.printStackTrace();
        }
        
        // Thread 시작
        Thread t = new Thread(this);
        t.start();
    }
    
    
    // ============================================
    // run() - 서버 메인 로직
    // ============================================
    public void run() {  // @Override 제거!
        try {
            // ServerSocket 생성 (포트 8080)
            ServerSocket serverSocket = new ServerSocket(8080);
            ta.append("Server started at " + new Date() + "\n");
            ta.append("Waiting for clients on port 8080...\n");
            
            // 무한 루프 - 클라이언트 accept
            while (true) {
                Socket socket = serverSocket.accept();
                clientNo++;
                
                // 클라이언트 정보 출력
                InetAddress inetAddress = socket.getInetAddress();
                ta.append("Client " + clientNo + " connected from " +
                    inetAddress.getHostAddress() + "\n");
                
                // 새 Thread 생성
                new Thread(new HandleAClient(socket, clientNo)).start();
            }
            
        } catch (IOException ex) {
            ta.append("Server error: " + ex.getMessage() + "\n");
            ex.printStackTrace();
        }
    }
    
    
    // ============================================
    // HandleAClient - 각 클라이언트 처리
    // ============================================
    class HandleAClient implements Runnable {
        private Socket socket;
        private int clientNum;
        
        public HandleAClient(Socket socket, int clientNum) {
            this.socket = socket;
            this.clientNum = clientNum;
        }
        
        public void run() {  
            try {
                // 스트림 생성
                DataInputStream inputFromClient = new DataInputStream(
                    socket.getInputStream());
                DataOutputStream outputToClient = new DataOutputStream(
                    socket.getOutputStream());
                
                ta.append("Thread started for client " + clientNum + "\n");
                
                // 클라이언트 요청 처리 루프
                while (true) {
                    // TODO: 명령어 읽기 및 처리
                    String command = inputFromClient.readUTF();
                    ta.append("Client " + clientNum + ": " + command + "\n");

                    String[] parts = command.split("\\|");  
                    String cmd = parts[0];

                                      
                    // TODO: 명령어 파싱 및 분기 처리
                    if (cmd.equals("LIST")) {
                        handleList(outputToClient);
                    }
                    else if (cmd.equals("UPLOAD")) {
                        handleUpload(parts, inputFromClient, outputToClient);
                    }
                    else if (cmd.equals("GET")) {
                        handleGet(parts, outputToClient);
                    }
                    else if (cmd.equals("DELETE")) {
                        handleDelete(parts, outputToClient);
                    }
                    else if (cmd.equals("STATS")) {
                        handleStats(parts, outputToClient);
                    }
                    else if (cmd.equals("DOWNLOAD")) {
                        handleDownload(parts, outputToClient);
                    }            
                    else {
                        outputToClient.writeUTF("ERROR|Unknown command");
                    }
                                        
                }
            } catch (IOException ex) {
                ta.append("Client " + clientNum + " disconnected\n");
            }
        }
        
        private void handleList(DataOutputStream output) throws IOException {
            ta.append("  Processing LIST command\n");
            try {
            	//DB에서 리스트를 String으로 받기
            	String listData = db.getDocumentListAsString();
            	
            	//클라이언트에게 실제 데이터 전송
            	output.writeUTF("SUCCESS|" + listData);
            	ta.append("  LIST: " + listData.split("\n").length + " documents sent\n");
            } catch(SQLException e) {
            	ta.append(" Database error: " + e.getMessage() + "\n");
            	output.writeUTF("ERROR|Database error");  
            }
        }
            
        
        private void handleUpload(String[] parts, DataInputStream input, 
                                 DataOutputStream output) throws IOException {
            ta.append("  Processing UPLOAD command\n");
            
            try {
            	String filename = parts[1];
            	String author = parts[2];
            	long fileSize = Long.parseLong(parts[3]);
            	
            	ta.append("    File: " + filename + ", Author: " + author + 
                        ", Size: " + fileSize + "\n");
            	
            	byte[] fileContent = new byte[(int)fileSize];
                input.readFully(fileContent);
                
                db.uploadDocument(filename, author, fileContent, fileSize);
                
                output.writeUTF("SUCCESS|File uploaded");
                ta.append("    Upload completed\n");
            }	catch (SQLException e) {
                ta.append("    Database error: " + e.getMessage() + "\n");
                output.writeUTF("ERROR|Database error");
            } 	catch (Exception e) {
                ta.append("    Upload error: " + e.getMessage() + "\n");
                output.writeUTF("ERROR|Upload failed");
            }
        }
            
        
        private void handleGet(String[] parts, DataOutputStream output) throws IOException {
            ta.append("  Processing GET command\n");
            
            try {
            	int id = Integer.parseInt(parts[1]);
            	byte[] fileData = db.getDocumentContent(id);
            	
            	if (fileData == null) {
            	   output.writeUTF("ERROR|Document not found");
            	   ta.append("  GET: Docment not found\n");
            	  
            	   return ; 
            	 }
            	
            	 output.writeInt(fileData.length);
            	 output.write(fileData);
            	 ta.append("    Upload completed\n");
            } catch (SQLException e) {
                ta.append("  Database error: " + e.getMessage() + "\n");
                output.writeUTF("ERROR|Database error");
                
            } catch (Exception e) {
                ta.append("    Upload error: " + e.getMessage() + "\n");
                output.writeUTF("ERROR|Download failed");
            }
        }

        
        private void handleDelete(String[] parts, DataOutputStream output) throws IOException {
            ta.append("  Processing DELETE command\n");
            try {

            	int id = Integer.parseInt(parts[1]);
            	boolean success = db.deleteDocument(id);
            	
            	if (success){
            	   output.writeUTF("SUCCESS|File deleted");
            	   ta.append("  DELETE: Document " + id + " deleted successfully\n");
            	  }
            	else {                    
                    output.writeUTF("ERROR|Document not found");
                    ta.append("  DELETE: Document " + id + " not found\n");
                }
            	 
            } catch (SQLException e) {
                ta.append("  Database error: " + e.getMessage() + "\n");
                output.writeUTF("ERROR|Database error");
                
            }
        } 
        
        
     // STATS 명령어 (Statistics 기능)
        private void handleStats(String[] parts, DataOutputStream output) throws IOException {
            ta.append("  Processing STATS command\n");
            
            try {
                if (parts.length < 2) {
                    output.writeUTF("ERROR|No IDs provided");
                    return;
                }
                
                String idsString = parts[1];
                String[] idArray = idsString.split(",");
                
                // String[] to List<Integer>
                List<Integer> ids = new ArrayList<>();
                for (String s : idArray) {
                    ids.add(Integer.parseInt(s.trim()));
                }
                
                String statsData = db.getDocumentSizes(ids);
                
                output.writeUTF("SUCCESS|" + statsData);
                ta.append("  STATS: " + ids.size() + " documents sent\n");
                
            } catch (SQLException e) {
                ta.append("  Database error: " + e.getMessage() + "\n");
                output.writeUTF("ERROR|Database error");
            } catch (Exception e) {
                ta.append("  Stats error: " + e.getMessage() + "\n");
                output.writeUTF("ERROR|Stats failed");
            }
        }
        
     // DOWNLOAD 명령어 (Compare 기능)
        private void handleDownload(String[] parts, DataOutputStream output) throws IOException {
            ta.append("  Processing DOWNLOAD command\n");
            
            try {
                int id = Integer.parseInt(parts[1]);
                byte[] fileData = db.getDocumentContent(id);
                
                if (fileData == null) {
                    output.writeInt(-1);  // 에러 표시
                    ta.append("  DOWNLOAD: Document not found\n");
                    return;
                }
                
                output.writeInt(fileData.length);
                output.write(fileData);
                output.flush();
                
                ta.append("  DOWNLOAD: " + fileData.length + " bytes sent\n");
                
            } catch (SQLException e) {
                ta.append("  Database error: " + e.getMessage() + "\n");
                output.writeInt(-1);
            } catch (Exception e) {
                ta.append("  Download error: " + e.getMessage() + "\n");
                output.writeInt(-1);
            }
        }        
    }
    
    
    // ============================================
    // main()
    // ============================================
    public static void main(String[] args) {
        Server server = new Server();
        server.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        server.setVisible(true);
    }
}