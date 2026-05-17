import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.Socket;
import java.net.UnknownHostException;

public class Client {
    public Runnable getRunnable(){
        return new Runnable() {
            @Override
            public void run() {
                int port = 8010;
                try {
                    InetAddress address = InetAddress.getByName("localhost");
                    Socket socket = new Socket(address, port);
                    try(
                            PrintWriter toSocket = new PrintWriter(socket.getOutputStream());
                            BufferedReader fromSocket = new BufferedReader(new InputStreamReader(socket.getInputStream()))
                            ){
                        toSocket.println("Hello from client : " + socket.getLocalSocketAddress());
                        String line = fromSocket.readLine();
                        System.out.println("Response from the server : " + line);
                    }
                } catch (UnknownHostException e) {
                    throw new RuntimeException(e);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }

            }
        };
    }

    public static void main(String[] args){
        Client client = new Client();
        for (int i = 0; i < 100; i++){
            try {
                Thread thread = new Thread(client.getRunnable());
                thread.start();
            } catch (Exception e) {
                e.printStackTrace();
            }

        }

    }
}
