import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import com.github.difflib.DiffUtils;
import com.github.difflib.patch.Patch;
import com.github.difflib.patch.AbstractDelta;
import com.github.difflib.patch.DeltaType;

public class CompareFrame extends JFrame {
    
    private JTextPane leftPane;
    private JTextPane rightPane;
    
    public CompareFrame(byte[] file1, byte[] file2, String name1, String name2) {
        super("Compare Documents");
        
        setLayout(new BorderLayout());
        
        // 상단 레이블
        JPanel topPanel = new JPanel(new GridLayout(1, 2));
        topPanel.add(new JLabel("  " + name1, SwingConstants.LEFT));
        topPanel.add(new JLabel("  " + name2, SwingConstants.LEFT));
        add(topPanel, BorderLayout.NORTH);
        
        // 중앙 비교 패널
        JPanel comparePanel = new JPanel(new GridLayout(1, 2, 10, 0));
        
        leftPane = new JTextPane();
        rightPane = new JTextPane();
        
        leftPane.setEditable(false);
        rightPane.setEditable(false);
        
        leftPane.setFont(new Font("Monospaced", Font.PLAIN, 12));
        rightPane.setFont(new Font("Monospaced", Font.PLAIN, 12));
        
        comparePanel.add(new JScrollPane(leftPane));
        comparePanel.add(new JScrollPane(rightPane));
        
        add(comparePanel, BorderLayout.CENTER);
        
        // 하단 범례
        JPanel legendPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        legendPanel.add(createLegendLabel("  Deleted  ", new Color(255, 200, 200)));
        legendPanel.add(createLegendLabel("  Added  ", new Color(200, 255, 200)));
        legendPanel.add(createLegendLabel("  Changed  ", new Color(255, 255, 200)));
        add(legendPanel, BorderLayout.SOUTH);
        
        // 파일 내용 비교
        String text1 = new String(file1);
        String text2 = new String(file2);
        
        showDifferences(text1, text2);
        
        setSize(1400, 900);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
    }
    
    private JLabel createLegendLabel(String text, Color color) {
        JLabel label = new JLabel(text);
        label.setOpaque(true);
        label.setBackground(color);
        label.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        return label;
    }
    
    private void showDifferences(String text1, String text2) {
        try {
            // 텍스트를 줄 단위로 분리
            List<String> original = Arrays.asList(text1.split("\n", -1));
            List<String> revised = Arrays.asList(text2.split("\n", -1));
            
            // Diff 계산
            Patch<String> patch = DiffUtils.diff(original, revised);
            
            // 기본 텍스트 설정
            leftPane.setText(text1);
            rightPane.setText(text2);
            
            // 스타일 준비
            StyledDocument leftDoc = leftPane.getStyledDocument();
            StyledDocument rightDoc = rightPane.getStyledDocument();
            
            Style deleteStyle = leftDoc.addStyle("Delete", null);
            StyleConstants.setBackground(deleteStyle, new Color(255, 200, 200));
            
            Style insertStyle = rightDoc.addStyle("Insert", null);
            StyleConstants.setBackground(insertStyle, new Color(200, 255, 200));
            
            Style changeStyleLeft = leftDoc.addStyle("ChangeLeft", null);
            StyleConstants.setBackground(changeStyleLeft, new Color(255, 255, 200));
            
            Style changeStyleRight = rightDoc.addStyle("ChangeRight", null);
            StyleConstants.setBackground(changeStyleRight, new Color(255, 255, 200));
            
            // Delta 순회하며 색상 적용
            for (AbstractDelta<String> delta : patch.getDeltas()) {
                DeltaType type = delta.getType();
                
                int sourcePos = delta.getSource().getPosition();
                int targetPos = delta.getTarget().getPosition();
                
                List<String> sourceLines = delta.getSource().getLines();
                List<String> targetLines = delta.getTarget().getLines();
                
                if (type == DeltaType.DELETE) {
                    // 왼쪽(원본)에서 삭제된 부분
                    int startPos = getCharPosition(text1, sourcePos);
                    int length = getLinesLength(sourceLines);
                    
                    if (startPos >= 0 && startPos + length <= leftDoc.getLength()) {
                        leftDoc.setCharacterAttributes(startPos, length, deleteStyle, false);
                    }
                    
                } else if (type == DeltaType.INSERT) {
                    // 오른쪽(수정본)에 추가된 부분
                    int startPos = getCharPosition(text2, targetPos);
                    int length = getLinesLength(targetLines);
                    
                    if (startPos >= 0 && startPos + length <= rightDoc.getLength()) {
                        rightDoc.setCharacterAttributes(startPos, length, insertStyle, false);
                    }
                    
                } else if (type == DeltaType.CHANGE) {
                    // 양쪽 모두 변경
                    int leftStart = getCharPosition(text1, sourcePos);
                    int leftLength = getLinesLength(sourceLines);
                    
                    int rightStart = getCharPosition(text2, targetPos);
                    int rightLength = getLinesLength(targetLines);
                    
                    if (leftStart >= 0 && leftStart + leftLength <= leftDoc.getLength()) {
                        leftDoc.setCharacterAttributes(leftStart, leftLength, changeStyleLeft, false);
                    }
                    
                    if (rightStart >= 0 && rightStart + rightLength <= rightDoc.getLength()) {
                        rightDoc.setCharacterAttributes(rightStart, rightLength, changeStyleRight, false);
                    }
                }
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error comparing files: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // 줄 번호를 텍스트 내 문자 위치로 변환
    private int getCharPosition(String text, int lineNumber) {
        if (lineNumber == 0) return 0;
        
        int pos = 0;
        int currentLine = 0;
        
        for (int i = 0; i < text.length() && currentLine < lineNumber; i++) {
            if (text.charAt(i) == '\n') {
                currentLine++;
            }
            pos++;
        }
        
        return pos;
    }
    
    // 여러 줄의 전체 길이 계산 (줄바꿈 포함)
    private int getLinesLength(List<String> lines) {
        int length = 0;
        for (int i = 0; i < lines.size(); i++) {
            length += lines.get(i).length();
            if (i < lines.size() - 1) {
                length += 1;  // \n
            }
        }
        return length;
    }
}