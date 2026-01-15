import java.sql.SQLException;


public class TestConnection {

	public static void main(String[] args) {
		String password = "1234";

		try {
			DatabaseManager db = new DatabaseManager(password); 
			System.out.println("Test completed successfully!");
		    db.close();
		} catch (SQLException e) {
		    e.printStackTrace();
		}

	}

}



// DriverManager.getConnection(url, user, password)
// DriverManager 클래스에 원래 있는 static 메서드
// MySQL 서버에 접속 시도
//  - url(주소), user(아이디), password(비밀번호)를 받음
//  - 연결에 성공하면 Connection 객체를 리턴
//  - 실패하면 SQLException 예외를 던짐

// connection.close()는 Connection 인터페이스에 원래 정의되어 있는 메서드

//