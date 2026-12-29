package folderForServers;

import java.io.IOException;
import java.net.ServerSocket;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@SuppressWarnings("InfiniteLoopStatement")
public class ChatServer implements TCPConnectionListener {
    public static void main(String[] args) {
        new ChatServer();
    }

    private final ArrayList<TCPConnection> connections = new ArrayList<>();
    private final Map<TCPConnection, String> nicknames = new HashMap<>();

    private ChatServer() {
        System.out.println("Сервер запущен...");
        try(ServerSocket serverSocket = new ServerSocket(4545)) {
            while(true) {
                try {
                    new TCPConnection(this, serverSocket.accept());
                } catch (IOException e) {
                    System.out.println("TCPConnection exception: " + e);
                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


    @Override
    public synchronized void onConnectionReady(TCPConnection tcpConnection) {
        connections.add(tcpConnection);
        sendToAllConnections("Подключился пользователь с IP: " + tcpConnection);
    }

    @Override
    public synchronized void onReceiveString(TCPConnection tcpConnection, String value) {
        if (!nicknames.containsKey(tcpConnection)) {
            nicknames.put(tcpConnection, value);
            sendToAllConnections("Подключился пользователь " + value);
            return;
        }
        sendToAllConnections(value);
    }

    @Override
    public synchronized void onDisconnect(TCPConnection tcpConnection) {
        connections.remove(tcpConnection);
        String nickname = nicknames.remove(tcpConnection);
        if (nickname != null) {
            sendToAllConnections("Пользователь " + nickname + " отключился");
        } else {
            sendToAllConnections("Пользователь отключился: " + tcpConnection);
        }
    }

    @Override
    public void onException(TCPConnection tcpConnection, IOException e) {
        System.out.println("TCPConnection exception: " + e);
    }

    private void sendToAllConnections(String value){
        System.out.println(value);
        for (TCPConnection connection : connections) {
            connection.sendString(value);
        }
    }
}
