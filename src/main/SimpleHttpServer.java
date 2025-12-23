package main;

import com.google.gson.Gson;
import dao.impl.UserImpl;
import dao.impl.ContactImpl;
import entities.User;
import entities.Contact;
import java.util.List;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class SimpleHttpServer {
    private static final int PORT = 8080; // On change de port pour être sûr
    private static final Gson gson = new Gson();
    private static final UserImpl userDao = new UserImpl();
    private static final ContactImpl contactDao = new ContactImpl();

    public static void main(String[] args) throws IOException {
        ServerSocket serverSocket = new ServerSocket(PORT);
        System.out.println("🌐 Serveur HTTP démarré sur http://localhost:" + PORT);
        System.out.println("📌 Prêt à recevoir des requêtes...");

        while (true) {
            Socket clientSocket = serverSocket.accept();
            new Thread(() -> handleClient(clientSocket)).start();
        }
    }

    private static void handleClient(Socket clientSocket) {
        try (
                BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)
        ) {
            // Lire la première ligne de la requête
            String requestLine = in.readLine();
            if (requestLine == null) return;

            System.out.println("📥 Requête: " + requestLine);

            // Analyser la méthode et le chemin
            String[] requestParts = requestLine.split(" ");
            String method = requestParts[0];
            String path = requestParts[1];

            // Lire les headers pour trouver Content-Length
            int contentLength = 0;
            String line;
            while (!(line = in.readLine()).isEmpty()) {
                if (line.startsWith("Content-Length:")) {
                    contentLength = Integer.parseInt(line.substring(15).trim());
                }
            }

            // Lire le corps si présent
            String body = "";
            if (contentLength > 0) {
                char[] bodyChars = new char[contentLength];
                in.read(bodyChars, 0, contentLength);
                body = new String(bodyChars);
            }

            // Gérer les routes
            String response = handleRoute(method, path, body);

            // Envoyer la réponse
            out.print(response);
            out.flush();

        } catch (Exception e) {
            System.err.println("💥 Erreur: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private static String handleRoute(String method, String path, String body) {
        // Headers communs
        String headers = "HTTP/1.1 200 OK\r\n" +
                "Content-Type: application/json\r\n" +
                "Access-Control-Allow-Origin: *\r\n" +
                "Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS\r\n" +
                "Access-Control-Allow-Headers: Content-Type\r\n" +
                "\r\n";

        try {
            // ROUTE: Connexion utilisateur
            if (method.equals("POST") && path.equals("/api/login")) {
                System.out.println("🔐 Tentative de connexion: " + body);

                User loginData = gson.fromJson(body, User.class);
                User user = userDao.login(loginData.getEmail(), loginData.getMot_de_passe());

                if (user != null) {
                    user.setMot_de_passe(null); // Sécurité
                    return headers + gson.toJson(new ApiResponse(true, "Connexion réussie", user));
                } else {
                    return "HTTP/1.1 401 Unauthorized\r\n" +
                            "Content-Type: application/json\r\n" +
                            "Access-Control-Allow-Origin: *\r\n" +
                            "\r\n" +
                            gson.toJson(new ApiResponse(false, "Email ou mot de passe incorrect", null));
                }
            }

            // ROUTE: Récupérer les contacts d'un utilisateur
            else if (method.equals("GET") && path.startsWith("/api/contacts/user/")) {
                String userIdStr = path.substring("/api/contacts/user/".length());
                int userId = Integer.parseInt(userIdStr);

                List<Contact> contacts = contactDao.getAllContactsByUser(userId);
                return headers + gson.toJson(new ApiResponse(true, "Contacts récupérés", contacts));
            }

            // ROUTE: Ajouter un contact
            else if (method.equals("POST") && path.equals("/api/contacts")) {
                Contact contact = gson.fromJson(body, Contact.class);
                int result = contactDao.add(contact);

                if (result > 0) {
                    return headers + gson.toJson(new ApiResponse(true, "Contact ajouté", contact));
                } else {
                    return "HTTP/1.1 500 Internal Server Error\r\n" +
                            "Content-Type: application/json\r\n" +
                            "Access-Control-Allow-Origin: *\r\n" +
                            "\r\n" +
                            gson.toJson(new ApiResponse(false, "Erreur lors de l'ajout", null));
                }
            }

            // ROUTE: Modifier un contact
            else if (method.equals("PUT") && path.startsWith("/api/contacts/")) {
                String contactIdStr = path.substring("/api/contacts/".length());
                int contactId = Integer.parseInt(contactIdStr);

                Contact contact = gson.fromJson(body, Contact.class);
                contact.setId(contactId);
                int result = contactDao.update(contact);

                if (result > 0) {
                    return headers + gson.toJson(new ApiResponse(true, "Contact modifié", contact));
                } else {
                    return "HTTP/1.1 500 Internal Server Error\r\n" +
                            "Content-Type: application/json\r\n" +
                            "Access-Control-Allow-Origin: *\r\n" +
                            "\r\n" +
                            gson.toJson(new ApiResponse(false, "Erreur lors de la modification", null));
                }
            }

            // ROUTE: Supprimer un contact
            else if (method.equals("DELETE") && path.startsWith("/api/contacts/")) {
                String contactIdStr = path.substring("/api/contacts/".length());
                int contactId = Integer.parseInt(contactIdStr);

                int result = contactDao.delete(contactId);

                if (result > 0) {
                    return headers + gson.toJson(new ApiResponse(true, "Contact supprimé", null));
                } else {
                    return "HTTP/1.1 500 Internal Server Error\r\n" +
                            "Content-Type: application/json\r\n" +
                            "Access-Control-Allow-Origin: *\r\n" +
                            "\r\n" +
                            gson.toJson(new ApiResponse(false, "Erreur lors de la suppression", null));
                }
            }

            // ROUTE: OPTIONS (pour CORS)
            else if (method.equals("OPTIONS")) {
                return "HTTP/1.1 200 OK\r\n" +
                        "Access-Control-Allow-Origin: *\r\n" +
                        "Access-Control-Allow-Methods: GET, POST, PUT, DELETE, OPTIONS\r\n" +
                        "Access-Control-Allow-Headers: Content-Type\r\n" +
                        "\r\n";
            }

            // ROUTE: Test
            else if (method.equals("GET") && path.equals("/api/test")) {
                return headers + "{\"status\": \"ok\", \"server\": \"Java HTTP Server\"}";
            }

            // ROUTE par défaut
            else {
                return headers + "{\"message\": \"Carnet de Contacts API\", \"endpoints\": [\"/api/login\", \"/api/contacts\"]}";
            }

        } catch (Exception e) {
            System.err.println("💥 Erreur dans handleRoute: " + e.getMessage());
            e.printStackTrace();

            return "HTTP/1.1 500 Internal Server Error\r\n" +
                    "Content-Type: application/json\r\n" +
                    "Access-Control-Allow-Origin: *\r\n" +
                    "\r\n" +
                    gson.toJson(new ApiResponse(false, "Erreur serveur: " + e.getMessage(), null));
        }
    }

    // Classe pour les réponses API standardisées
    static class ApiResponse {
        boolean success;
        String message;
        Object data;

        public ApiResponse(boolean success, String message, Object data) {
            this.success = success;
            this.message = message;
            this.data = data;
        }
    }
}