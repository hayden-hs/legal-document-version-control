import javax.swing.*;
import java.awt.*;
import java.io.*;
import org.jfree.chart.*;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;

public class StatisticsFrame extends JFrame {
    
    private DataInputStream inputFromServer;
    private DataOutputStream outputToServer;
    
    public StatisticsFrame(DataInputStream input, DataOutputStream output, int[] selectedIds) {
        super("Document Size Statistics");
        
        this.inputFromServer = input;
        this.outputToServer = output;
        
        // ID 배열을 "1,2,3" 형식 문자열로 변환
        StringBuilder idsBuilder = new StringBuilder();
        for (int i = 0; i < selectedIds.length; i++) {
            idsBuilder.append(selectedIds[i]);
            if (i < selectedIds.length - 1) {
                idsBuilder.append(",");
            }
        }
        String idsString = idsBuilder.toString();
        
        try {
            // 서버에 요청
            outputToServer.writeUTF("STATS|" + idsString);
            outputToServer.flush();
            
            // 응답 받기
            String response = inputFromServer.readUTF();
            String[] parts = response.split("\\|", 2);
            
            if (parts[0].equals("SUCCESS")) {
                String data = parts[1];
                
                // 차트 생성
                JFreeChart chart = createChart(data);
                ChartPanel chartPanel = new ChartPanel(chart);
                chartPanel.setPreferredSize(new Dimension(800, 600));
                
                add(chartPanel);
                
            } else {
                JLabel errorLabel = new JLabel("Error: " + parts[1], SwingConstants.CENTER);
                add(errorLabel);
            }
            
        } catch (IOException e) {
            JLabel errorLabel = new JLabel("Failed to load statistics!", SwingConstants.CENTER);
            add(errorLabel);
            e.printStackTrace();
        }
        
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
    }
    
    private JFreeChart createChart(String data) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        
        // 데이터 파싱: "id|filename|version|size\n"
        String[] lines = data.split("\n");
        for (String line : lines) {
            if (line.trim().isEmpty()) continue;
            
            String[] parts = line.split("\\|");
            if (parts.length >= 4) {
                String filename = parts[1];
                int version = Integer.parseInt(parts[2]);
                long fileSize = Long.parseLong(parts[3]);
                
                String label = filename + " v" + version;
                dataset.addValue(fileSize, "File Size", label);
            }
        }
        
        // LineChart 생성
        JFreeChart chart = ChartFactory.createLineChart(
            "Document Size Trends",           // 제목
            "Document",                        // X축
            "Size (bytes)",                    // Y축
            dataset,                           // 데이터
            PlotOrientation.VERTICAL,
            true,                              // 범례 표시
            true,                              // 툴팁 표시
            false                              // URL 미사용
        );
        
        // 차트 스타일 설정
        chart.setBackgroundPaint(Color.WHITE);
        
        return chart;
    }
}