package clases;

import com.google.gson.*;
import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;

public class JsonCreator {

    // Clase interna para mostrar el progreso con un JDialog personalizado
    private static class ProgresoDialog extends JDialog {
        private final JLabel label;

        public ProgresoDialog(Frame owner) {
            super(owner, "Actualizando Pokédex", false);
            label = new JLabel("Iniciando...", SwingConstants.CENTER);
            label.setFont(new Font("Arial", Font.PLAIN, 18));
            add(label);
            setSize(350, 100);
            setLocationRelativeTo(owner);
            setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        }

        public void actualizarMensaje(String mensaje) {
            SwingUtilities.invokeLater(() -> label.setText(mensaje));
        }
    }

    public void actualizarPokemones() {
        JsonArray listaFinal = new JsonArray();

        JFrame frame = new JFrame();
        frame.setUndecorated(true);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setVisible(false);

        ProgresoDialog progresoDialog = new ProgresoDialog(frame);
        progresoDialog.setVisible(true);

        try {
            JOptionPane.showMessageDialog(null, "Conectando a la API para obtener la lista de Pokémon...");

            // Obtener lista completa de Pokémon desde la API con limit alto para evitar paginación
            URL urlList = new URL("https://pokeapi.co/api/v2/pokemon?limit=1302");
            HttpURLConnection conList = (HttpURLConnection) urlList.openConnection();
            conList.setRequestMethod("GET");

            BufferedReader inList = new BufferedReader(new InputStreamReader(conList.getInputStream()));
            StringBuilder contentList = new StringBuilder();
            String inputLine;
            while ((inputLine = inList.readLine()) != null) {
                contentList.append(inputLine);
            }
            inList.close();
            conList.disconnect();

            JsonObject jsonList = JsonParser.parseString(contentList.toString()).getAsJsonObject();
            JsonArray results = jsonList.getAsJsonArray("results");

            JOptionPane.showMessageDialog(null, "Procesando " + results.size() + " Pokémon...");

            for (int i = 0; i < results.size(); i++) {
                JsonObject pokemonEntry = results.get(i).getAsJsonObject();
                String speciesUrl = pokemonEntry.get("url").getAsString();

                // Extraer id del URL
                int lastSlashIndex = speciesUrl.lastIndexOf('/', speciesUrl.length() - 2);
                int id = Integer.parseInt(speciesUrl.substring(lastSlashIndex + 1, speciesUrl.length() - 1));

                String nombreEspanol = obtenerNombreEnEspanol("https://pokeapi.co/api/v2/pokemon-species/" + id);
                if ("???".equals(nombreEspanol)) {
                    break;  // Detener si no se encuentra nombre en español (fin de lista válida)
                }

                // Actualizar el mensaje en la ventana del progreso
                progresoDialog.actualizarMensaje("Guardando: " + nombreEspanol);

                String tipos = obtenerTipos("https://pokeapi.co/api/v2/pokemon/" + id);

                JsonObject jsonPokemon = new JsonObject();
                jsonPokemon.addProperty("id", String.format("%03d", id));
                jsonPokemon.addProperty("name_es", nombreEspanol);
                jsonPokemon.addProperty("types", tipos);
                jsonPokemon.addProperty("name_en", pokemonEntry.get("name").getAsString());

                listaFinal.add(jsonPokemon);
            }

            String jsonPretty = new GsonBuilder().setPrettyPrinting().create().toJson(listaFinal);

            String userHome = System.getProperty("user.home");
            File file = new File(userHome, "PokePokedex/pokemon_db.json");
            file.getParentFile().mkdirs();

            try (FileWriter writer = new FileWriter(file)) {
                writer.write(jsonPretty);
            }

            JOptionPane.showMessageDialog(null, "Lista de Pokémon actualizada correctamente.");

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Ocurrió un error al actualizar la lista.");
        } finally {
            progresoDialog.dispose();
            frame.dispose();
        }
    }

    private static String obtenerNombreEnEspanol(String urlSpecies) {
        try {
            HttpURLConnection con = (HttpURLConnection) new URL(urlSpecies).openConnection();
            con.setRequestMethod("GET");
            BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
            StringBuilder content = new StringBuilder();
            String line;
            while ((line = in.readLine()) != null) {
                content.append(line);
            }
            in.close();
            con.disconnect();

            JsonObject json = JsonParser.parseString(content.toString()).getAsJsonObject();
            JsonArray namesArray = json.getAsJsonArray("names");

            for (JsonElement e : namesArray) {
                JsonObject obj = e.getAsJsonObject();
                String lang = obj.getAsJsonObject("language").get("name").getAsString();
                if ("es".equals(lang)) {
                    return capitalize(obj.get("name").getAsString());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "???";
    }

    private static String obtenerTipos(String urlPokemon) {
        try {
            HttpURLConnection con = (HttpURLConnection) new URL(urlPokemon).openConnection();
            con.setRequestMethod("GET");
            BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
            StringBuilder content = new StringBuilder();
            String line;
            while ((line = in.readLine()) != null) {
                content.append(line);
            }
            in.close();
            con.disconnect();

            JsonObject json = JsonParser.parseString(content.toString()).getAsJsonObject();
            JsonArray typesArray = json.getAsJsonArray("types");

            StringBuilder tipos = new StringBuilder();
            for (int i = 0; i < typesArray.size(); i++) {
                JsonObject typeEntry = typesArray.get(i).getAsJsonObject();
                String typeName = typeEntry.getAsJsonObject("type").get("name").getAsString();
                tipos.append(capitalize(typeName));
                if (i < typesArray.size() - 1) {
                    tipos.append(" / ");
                }
            }
            return tipos.toString();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "???";
    }

    private static String capitalize(String str) {
        if (str == null || str.isEmpty()) return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }
}
