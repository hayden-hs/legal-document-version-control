import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.Socket; 
import javax.swing.table.DefaultTableModel; 
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import java.io.File;
import java.nio.file.Files;

public class SimpleClient extends JFrame {
    
    // ===== 네트워크 관련 =====
    private Socket socket;
    private DataInputStream inputFromServer;
    private DataOutputStream outputToServer;
    
    // ===== GUI 컴포넌트 =====
    private JTable documentTable;
    private JButton refreshButton;
    private JButton uploadButton;
    private JButton deleteButton;
    private JButton statisticsButton;
    private JButton compareButton;
    
    // ===== 생성자 =====
    public SimpleClient() {
        super("Document Version Control System");
        
        // TODO: GUI 설정
        // 1. 레이아웃 설정
        this.setLayout(new BorderLayout());
        
        // 2. JTable 생성 (JTableDemo 참고)
        String[] columnNames = {"ID", "Filename", "Version", "Author", "Date", "Size"};
        DefaultTableModel model = new DefaultTableModel(columnNames, 0);
        documentTable = new JTable(model);
        
        // 3. JScrollPane으로 감싸기
        JScrollPane scrollPane = new JScrollPane(documentTable);
        this.add(scrollPane, BorderLayout.CENTER);
        
        // 4. 버튼 패널 (InvestmentFrame 참고)
        JPanel buttonPanel = new JPanel();
        refreshButton = new JButton("Refresh");
        uploadButton = new JButton("Upload");
        deleteButton = new JButton("Delete");
        statisticsButton = new JButton("Statistics");
        compareButton = new JButton("Compare");
                
        buttonPanel.add(refreshButton);
        buttonPanel.add(uploadButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(statisticsButton);  
        buttonPanel.add(compareButton); 
        
        this.add(buttonPanel, BorderLayout.SOUTH);
        
        // 5. 이벤트 리스너 (ListViewer 참고)
        refreshButton.addActionListener(e -> refreshDocumentList());  // ← 메서드 이름
        uploadButton.addActionListener(e -> uploadFile());
        deleteButton.addActionListener(e -> deleteDocument());
        statisticsButton.addActionListener(e -> showStatistics());
        compareButton.addActionListener(e -> compareDocuments());
        
        // 6. 프레임 설정
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
             
        
        // 7. 서버 연결
        try {
            connectToServer();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Server connection failed!");
            System.exit(1);
        }
        
        
    }
    
    // ===== 서버 연결 =====
    private void connectToServer() throws IOException {
        // TODO: Client.java 생성자 참고
    	 socket = new Socket("localhost", 8080);
    	    
    	 inputFromServer = new DataInputStream(socket.getInputStream());
    	 outputToServer = new DataOutputStream(socket.getOutputStream());
    	    
    	 System.out.println("Connected to server!");    	
    }
    
    // ===== 문서 리스트 가져오기 =====
	private void refreshDocumentList() {
		// TODO: Client.java의 listDocuments() 참고
		// 1. "LIST" 명령어 보내기
		try {
			outputToServer.writeUTF("LIST");
			outputToServer.flush();

			// 2. 응답 받기
			String response = inputFromServer.readUTF();

			// Step 3: 파싱
			String[] parts = response.split("\\|", 2);

			// TODO: JTable 업데이트
			if (parts[0].equals("SUCCESS")) {
				String listData = parts[1];
				System.out.println("Received data: " + listData);  
				
				DefaultTableModel model = (DefaultTableModel) documentTable.getModel();
				model.setRowCount(0); // 기존 데이터 삭제

				String[] lines = listData.split("\n");
				System.out.println("Lines count: " + lines.length); 
				
				for (String line : lines) {
					System.out.println("Processing line: " + line); 
					if (line.trim().isEmpty())
						continue; // 빈 줄 스킵

					String[] columns = line.split("\\|");
					System.out.println("Columns: " + columns.length); 
					// columns: [ID, filename, version, author, date, size]

					model.addRow(columns); // Object[] 배열로 추가
				}
			} else {
				JOptionPane.showMessageDialog(this, "Error: " + parts[1]);
			}
		} catch (IOException e) {
			JOptionPane.showMessageDialog(this, "Communication error!");
			e.printStackTrace();
		}
	}
    
    // ===== 파일 업로드 =====
	private void uploadFile() {
		try {
			// TODO 1-1: JFileChooser 객체 생성
			JFileChooser fileChooser = new JFileChooser();

			// TODO 2-1: showOpenDialog 호출
			int result = fileChooser.showOpenDialog(this);

			// TODO 3-1: 사용자가 취소했는지 확인
			if (result != JFileChooser.APPROVE_OPTION) {
				return; // 메서드 종료
			}

			// TODO 4-1: 선택된 파일 객체 가져오기
			File selectedFile = fileChooser.getSelectedFile();

			// TODO 4-2: 파일 이름 가져오기
			String filename = selectedFile.getName();

			// TODO 5-1: JOptionPane으로 입력 다이얼로그
			String author = JOptionPane.showInputDialog(this, "Enter author name:");

			// TODO 5-2: 취소 또는 빈 입력 확인
			if (author == null || author.trim().isEmpty()) {
				return;
			}
			// TODO 6-1: Files.readAllBytes로 파일 읽기
			byte[] content = Files.readAllBytes(selectedFile.toPath());

			// TODO 7-1: "UPLOAD|filename|author|size" 형식
			String command = "UPLOAD|" + filename + "|" + author + "|" + content.length;

			// TODO 8-1: 명령어 전송
			outputToServer.writeUTF(command);
			outputToServer.flush();

			// TODO 9-1: byte[] 전송
			outputToServer.write(content);
			outputToServer.flush();

			// TODO 10-1: 서버 응답 읽기
			String response = inputFromServer.readUTF();

			// TODO 10-2: | 로 나누기
			String[] parts = response.split("\\|");

			// TODO 11-1: SUCCESS 확인
			if (parts[0].equals("SUCCESS")) {
				// TODO 11-2: 성공 메시지
				JOptionPane.showMessageDialog(this, "Upload successful!");
				refreshDocumentList();

			} else {
				// TODO 11-4: 에러 메시지
				JOptionPane.showMessageDialog(this, "Error: " + parts[1]);
			}

			
		} catch (IOException e) {
			// TODO 12-2: 에러 처리
			JOptionPane.showMessageDialog(this, "Upload failed!");
			e.printStackTrace();
		}

	}
    
    // ===== 문서 삭제 =====
    private void deleteDocument() {
        // TODO: JTable에서 선택된 행 가져오기
    	// Step 1: 선택된 행 확인
        int selectedRow = documentTable.getSelectedRow();
        
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a document!");
            return;
        }
        
        // Step 2: ID 가져오기
        Object idObj = documentTable.getValueAt(selectedRow, 0);
        int id = Integer.parseInt(idObj.toString());
        
        // Step 3: 확인 다이얼로그
        int confirm = JOptionPane.showConfirmDialog(
            this, 
            "Delete document ID " + id + "?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION
        );
        
        if (confirm != JOptionPane.YES_OPTION) {
            return;  // 취소
        }
        
        try {
            // Step 4: 명령어 전송 (Client.java 참고)
            String command = "DELETE|" +id;
            outputToServer.writeUTF(command);
            outputToServer.flush();
            
            // Step 5: 응답 받기
            String response = inputFromServer.readUTF();
            String[] parts = response.split("\\|");
            
            // Step 6: 성공/실패 처리
            if (parts[0].equals("SUCCESS")) {
                JOptionPane.showMessageDialog(this, "Delete successful!");
                refreshDocumentList();  // 테이블 새로고침
            } else {
                JOptionPane.showMessageDialog(this, "Error: " + parts[1]);
            }
            
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Delete failed!");
            e.printStackTrace();
            }
        }
    private void showStatistics() {
        int[] selectedRows = documentTable.getSelectedRows();
        
        if (selectedRows.length < 2) {
            JOptionPane.showMessageDialog(this, 
                "Please select at least 2 documents for statistics!");
            return;
        }
        
        // 선택된 행들의 ID 추출
        int[] selectedIds = new int[selectedRows.length];
        for (int i = 0; i < selectedRows.length; i++) {
            Object idObj = documentTable.getValueAt(selectedRows[i], 0);
            selectedIds[i] = Integer.parseInt(idObj.toString());
        }
        
        // StatisticsFrame 열기
        StatisticsFrame statsFrame = new StatisticsFrame(
            inputFromServer, outputToServer, selectedIds
        );
        statsFrame.setVisible(true);
    }

    // ========================================
    // Compare 기능
    // ========================================
    private void compareDocuments() {
        int[] selectedRows = documentTable.getSelectedRows();
        
        if (selectedRows.length != 2) {
            JOptionPane.showMessageDialog(this, 
                "Please select exactly 2 documents to compare!");
            return;
        }
        
        try {
            // 첫 번째 문서
            int id1 = Integer.parseInt(documentTable.getValueAt(selectedRows[0], 0).toString());
            String filename1 = documentTable.getValueAt(selectedRows[0], 1).toString();
            String version1 = documentTable.getValueAt(selectedRows[0], 2).toString();
            String name1 = filename1 + " v" + version1;
            
            // 두 번째 문서
            int id2 = Integer.parseInt(documentTable.getValueAt(selectedRows[1], 0).toString());
            String filename2 = documentTable.getValueAt(selectedRows[1], 1).toString();
            String version2 = documentTable.getValueAt(selectedRows[1], 2).toString();
            String name2 = filename2 + " v" + version2;
            
            // 두 파일 다운로드
            byte[] file1 = downloadDocument(id1);
            byte[] file2 = downloadDocument(id2);
            
            if (file1 == null || file2 == null) {
                JOptionPane.showMessageDialog(this, "Failed to download documents!");
                return;
            }
            
            // CompareFrame 열기
            CompareFrame compareFrame = new CompareFrame(file1, file2, name1, name2);
            compareFrame.setVisible(true);
            
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Failed to compare documents!");
            ex.printStackTrace();
        }
    }

    private byte[] downloadDocument(int id) throws IOException {
        // 서버에 다운로드 요청
        outputToServer.writeUTF("DOWNLOAD|" + id);
        outputToServer.flush();
        
        // 파일 크기 받기
        int fileSize = inputFromServer.readInt();
        
        if (fileSize == -1) {
            return null;  // 에러
        }
        
        // 파일 데이터 받기
        byte[] fileData = new byte[fileSize];
        inputFromServer.readFully(fileData);
        
        return fileData;
    }
    
    
    // ===== main =====
    public static void main(String[] args) {
        SimpleClient client = new SimpleClient();
        client.setVisible(true);
    }
}