package utils;

import java.io.*;

public class SessionManager {
    private static final String SESSION_FILE = "session.dat";

    // Lưu ID người dùng hiện tại
    public static void saveSession(int userId) {
        try (FileWriter fw = new FileWriter(SESSION_FILE)) {
            fw.write(String.valueOf(userId));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Đọc lại session nếu có
    public static Integer getSavedSession() {
        File f = new File(SESSION_FILE);
        if (!f.exists()) return null;

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line = br.readLine();
            if (line != null && !line.isEmpty()) {
                return Integer.parseInt(line);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    // Xóa session khi đăng xuất
    public static void clearSession() {
        File f = new File(SESSION_FILE);
        if (f.exists()) f.delete();
    }
}
