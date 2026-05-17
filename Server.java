package chatclientfx;

import java.io.*;
import java.net.*;
import java.sql.*;
import java.util.*;
import java.time.LocalDateTime;

public class Server {

    static List<DataOutputStream> clients =
            Collections.synchronizedList(new ArrayList<>());

    static List<String> activeUsers =
            Collections.synchronizedList(new ArrayList<>());

    static Map<DataOutputStream, String> userMap =
            Collections.synchronizedMap(new HashMap<>());

    public static void main(String[] args) {

        try {
            ServerSocket serverSocket = new ServerSocket(5000);
            System.out.println("Server started...");

            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("Client connected");

                DataOutputStream out =
                        new DataOutputStream(socket.getOutputStream());

                clients.add(out);

                Thread t = new Thread(() ->
                        handleClient(socket, out)
                );

                t.start();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= CLIENT HANDLER =================
    public static void handleClient(Socket socket, DataOutputStream out) {

        String username = null;

        try {
            DataInputStream in =
                    new DataInputStream(socket.getInputStream());

            username = in.readUTF();

            userMap.put(out, username);
            activeUsers.add(username);

            System.out.println(username + " joined");

            broadcastUsers();

            while (true) {

                String type = in.readUTF();

                // ================= TEXT =================
                if (type.equals("TEXT")) {

                    String sender = in.readUTF();
                    String msg = in.readUTF();

                    System.out.println(sender + ": " + msg);

                    saveMessage(sender, msg);
                    broadcastText(sender, msg);
                }

                // ================= PRIVATE =================
                else if (type.equals("PRIVATE")) {

                    String sender = in.readUTF();
                    String recipient = in.readUTF();
                    String msg = in.readUTF();

                    System.out.println("PRIVATE " + sender + " -> " + recipient + ": " + msg);

                    saveMessage(sender, msg);
                    broadcastPrivate(sender, recipient, msg);
                }

                // ================= FILE =================
                else if (type.equals("FILE")) {

                    String sender = in.readUTF();
                    String fileName = in.readUTF();
                    long size = in.readLong();

                    File folder = new File("server_files");
                    if (!folder.exists()) folder.mkdir();

                    FileOutputStream fos =
                            new FileOutputStream("server_files/" + fileName);

                    byte[] buffer = new byte[4096];
                    int read;
                    long remaining = size;

                    while (remaining > 0 &&
                            (read = in.read(buffer, 0,
                                    (int) Math.min(buffer.length, remaining))) != -1) {

                        fos.write(buffer, 0, read);
                        remaining -= read;
                    }

                    fos.close();

                    System.out.println("File received: " + fileName);

                    saveFile(sender, fileName, size);
                    broadcastFile(sender, fileName);
                }
            }

        } catch (Exception e) {

            System.out.println(username + " disconnected");

            clients.remove(out);

            String user = userMap.get(out);

            if (user != null) {
                activeUsers.remove(user);
                userMap.remove(out);
                broadcastUsers();
            }
        }
    }

    // ================= USERS =================
    public static void broadcastUsers() {

        synchronized (clients) {
            try {

                for (DataOutputStream client : clients) {

                    client.writeUTF("USERS");
                    client.writeInt(activeUsers.size());

                    for (String user : activeUsers) {
                        client.writeUTF(user);
                    }
                    client.flush();
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // ================= TEXT BROADCAST =================
    public static void broadcastText(String sender, String msg) {

        synchronized (clients) {
            try {

                for (DataOutputStream client : clients) {

                    client.writeUTF("TEXT");
                    client.writeUTF(sender);
                    client.writeUTF(msg);
                    client.flush();
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // ================= PRIVATE BROADCAST =================
    public static void broadcastPrivate(String sender, String recipient, String msg) {

        synchronized (clients) {
            try {

                for (DataOutputStream client : clients) {
                    String user = userMap.get(client);

                    if (recipient.equals(user) || sender.equals(user)) {
                        client.writeUTF("PRIVATE");
                        client.writeUTF(sender);
                        client.writeUTF(recipient);
                        client.writeUTF(msg);
                        client.flush();
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // ================= FILE BROADCAST =================
    public static void broadcastFile(String sender, String fileName) {

        synchronized (clients) {
            try {

                for (DataOutputStream client : clients) {

                    client.writeUTF("FILE");
                    client.writeUTF(sender);
                    client.writeUTF(fileName);
                    client.flush();
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // ================= SAVE MESSAGE (FIXED) =================
    public static void saveMessage(String sender, String msg) {

        try {

            Connection conn = DBConnection.connect();

            String sql =
                    "INSERT INTO messages1(sender, message, timestamp) VALUES(?, ?, ?)";

            PreparedStatement pst = conn.prepareStatement(sql);

            pst.setString(1, sender);
            pst.setString(2, msg);
            pst.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));

            pst.executeUpdate();

            System.out.println("Message saved ✔");

        } catch (Exception e) {
            System.out.println("Message DB error:");
            e.printStackTrace();
        }
    }

    // ================= SAVE FILE (FIXED) =================
    public static void saveFile(String sender, String fileName, long size) {

        try {

            Connection conn = DBConnection.connect();

            String sql =
                    "INSERT INTO files(sender, file_name, file_size, timestamp) VALUES(?, ?, ?, ?)";

            PreparedStatement pst = conn.prepareStatement(sql);

            pst.setString(1, sender);
            pst.setString(2, fileName);
            pst.setLong(3, size);
            pst.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));

            pst.executeUpdate();

            System.out.println("File saved ✔");

        } catch (Exception e) {
            System.out.println("File DB error:");
            e.printStackTrace();
        }
    }
}