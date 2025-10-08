package org.example;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Iterator;

public class MusicServer {
    // Объявляем список потоков клиентов
    ArrayList<ObjectOutputStream> clientOutputStreams = new ArrayList<>();

    public static void main(String[] args) {
        new MusicServer().go();
    }

    public class ClientHandler implements Runnable {
        ObjectInputStream in;
        ObjectOutputStream out;
        Socket socket;

        public ClientHandler(Socket socket, ObjectOutputStream outStream) {
            try {
                this.socket = socket;
                this.out = outStream;
                this.in = new ObjectInputStream(socket.getInputStream());
                synchronized (clientOutputStreams) {
                    clientOutputStreams.add(out);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        public void run() {
            try {
                Object o1, o2;
                while ((o1 = in.readObject()) != null) {
                    o2 = in.readObject();
                    tellEveryone(o1, o2);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            } finally {
                try {
                    socket.close();
                } catch (Exception e) {
                }
            }
        }
    }

    public void go() {
        try {
            ServerSocket serverSock = new ServerSocket(4242);
            while (true) {
                Socket clientSocket = serverSock.accept();
                ObjectOutputStream outStream = new ObjectOutputStream(clientSocket.getOutputStream());
                Thread t = new Thread(new ClientHandler(clientSocket, outStream));
                t.start();
                System.out.println("got a connection");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void tellEveryone(Object one, Object two) {
        synchronized (clientOutputStreams) {
            Iterator<ObjectOutputStream> it = clientOutputStreams.iterator();
            while (it.hasNext()) {
                try {
                    ObjectOutputStream out = it.next();
                    out.writeObject(one);
                    out.writeObject(two);
                    out.flush();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }
}