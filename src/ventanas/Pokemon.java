/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package ventanas;

import bryanDev.util.config.GlobalStyle;
import com.google.gson.JsonParser;
import java.awt.Color;
import java.awt.Image;
import java.util.List;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import javax.imageio.ImageIO;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import java.util.HashSet;
import java.util.Set;
import java.util.ArrayList;
import java.util.Comparator;
import com.google.gson.JsonObject;

public class Pokemon extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Pokemon.class.getName());

    GlobalStyle global = new GlobalStyle();
    DefaultTableModel movimiento = new DefaultTableModel();
    DefaultTableModel lineaEvolutiva = new DefaultTableModel();
    DefaultTableModel formaAlternativa = new DefaultTableModel();

    int pokemonId;
    Object variantId;
    String idioma = "es";
    String nombre = "";
    String PDefault = "";
    String PShiny = "";
    boolean shiny = false;
    boolean exito = false;
    StringBuilder descripciones = new StringBuilder();
    StringBuilder ubicaciones = new StringBuilder();
    StringBuilder evoluciones = new StringBuilder();
    String css = global.Panel().CSS();
    List<String> formas;
    String nombreFinal;

    public Pokemon() {
        initComponents();
    }

    public Pokemon(int id) {
        initComponents();

        pokemonId = id;

        global.Frame().configureFrame(this, "Pokemón", "");

        global.Table().style(TableEvolucion, ScrollEvolucion, lineaEvolutiva, new String[]{"Linea", "Evolutiva"});
        global.Table().style(TableMovimiento, ScrollMovimiento, movimiento, new String[]{"Movimiento", "Nivel", "Metodo"});
        global.Table().style(TableALlernativo, ScrollAlternativo, formaAlternativa, new String[]{"Id", "Forma Alternativa"});

        global.TextField().style(TxtTipos);
        global.TextField().style(TxtNombre);
        global.TextField().style(TxtAltura);
        global.TextField().style(TxtPeso);

        ProgressBar.setForeground(Color.GREEN);
        ProgressBar.setBackground(Color.LIGHT_GRAY);

        TxtTipos.setText("");
        TxtNombre.setText("");
        TxtAltura.setText("");
        TxtPeso.setText("");

        actualizar(pokemonId);

        global.Button().style(BtnStprite);

        global.ComboBox().style(CmbIdioma);

        PaneUbicacion.setContentType("text/html");
        PanelDescripcion.setContentType("text/html");

        TableALlernativo.getColumnModel().getColumn(0).setMinWidth(0);
        TableALlernativo.getColumnModel().getColumn(0).setMaxWidth(0);
        TableALlernativo.getColumnModel().getColumn(0).setWidth(0);
        TableALlernativo.getColumnModel().getColumn(0).setPreferredWidth(0);

        TableEvolucion.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int filaSeleccionada = TableEvolucion.getSelectedRow();
                if (filaSeleccionada >= 0) {
                    Object valorId = lineaEvolutiva.getValueAt(filaSeleccionada, 0);

                    int id = 0;
                    if (valorId instanceof Integer) {
                        id = (Integer) valorId;
                    } else if (valorId != null) {
                        try {
                            id = Integer.parseInt(valorId.toString());
                        } catch (NumberFormatException ex) {
                            System.err.println("Error al parsear ID: " + ex.getMessage());
                        }
                    }
                    actualizar(id);
                    ProgressBar.setValue(1);

                }
            }
        });

        TableALlernativo.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int filaSeleccionada = TableALlernativo.getSelectedRow();
                if (filaSeleccionada >= 0) {
                    Object valorId = TableALlernativo.getValueAt(filaSeleccionada, 0);

                    if (valorId != null && !valorId.equals(variantId)) {
                        try {
                            int idForma = Integer.parseInt(valorId.toString());
                            cargarPokemonForma(idForma);
                            variantId = valorId;
                            ProgressBar.setValue(1);
                        } catch (NumberFormatException ex) {
                            System.err.println("El valor de la tabla no es un número válido: " + valorId);
                        }
                    }
                }
            }
        });

        ImageIcon wallpaper = new ImageIcon("src/img/Wallpaper2.jpg");
        Icon icon = new ImageIcon(wallpaper.getImage().getScaledInstance(LabelWallpaper.getWidth(),
                LabelWallpaper.getHeight(), Image.SCALE_DEFAULT));

        LabelWallpaper.setIcon(icon);

    }

    public void actualizar(int Id) {

        pokemonId = Id;

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                shiny = false;
                buscarEs();

                ubicaciones();
                ProgressBar.setValue(2);

                buscar();
                PanelDescripcion.setText(css + descripciones.toString());
                PaneUbicacion.setText(css + ubicaciones.toString());
                ProgressBar.setValue(3);

                formas();
                evoluciones();

                ProgressBar.setValue(4);

                PanelDescripcion.setCaretPosition(0);
                PaneUbicacion.setCaretPosition(0);

                getImg();

                if (exito) {
                    ProgressBar.setValue(0);
                }

                return null;

            }
        }.execute();
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        BtnStprite = new javax.swing.JButton();
        TxtNombre = new javax.swing.JTextField();
        TxtPeso = new javax.swing.JTextField();
        CmbIdioma = new javax.swing.JComboBox<>();
        ScrollUbicacion = new javax.swing.JScrollPane();
        PaneUbicacion = new javax.swing.JTextPane();
        TxtTipos = new javax.swing.JTextField();
        TxtAltura = new javax.swing.JTextField();
        ScrollMovimiento = new javax.swing.JScrollPane();
        TableMovimiento = new javax.swing.JTable();
        ScrollDescripcion = new javax.swing.JScrollPane();
        PanelDescripcion = new javax.swing.JTextPane();
        ScrollEvolucion = new javax.swing.JScrollPane();
        TableEvolucion = new javax.swing.JTable();
        ProgressBar = new javax.swing.JProgressBar();
        ScrollAlternativo = new javax.swing.JScrollPane();
        TableALlernativo = new javax.swing.JTable();
        LabelWallpaper = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        BtnStprite.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BtnStpriteActionPerformed(evt);
            }
        });
        getContentPane().add(BtnStprite, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 30, 240, 220));

        TxtNombre.setEditable(false);
        TxtNombre.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        TxtNombre.setText("Nombre y Id del pokemon completos separados por guion");
        getContentPane().add(TxtNombre, new org.netbeans.lib.awtextra.AbsoluteConstraints(570, 30, 490, 40));

        TxtPeso.setEditable(false);
        TxtPeso.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        TxtPeso.setText("Peso que tiene ");
        getContentPane().add(TxtPeso, new org.netbeans.lib.awtextra.AbsoluteConstraints(900, 70, 160, 40));

        CmbIdioma.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Descripción en Español", "Descripción en Ingles", "Descripción en Japones", "Descripción en Coreano" }));
        CmbIdioma.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                CmbIdiomaItemStateChanged(evt);
            }
        });
        getContentPane().add(CmbIdioma, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 220, 300, 40));

        PaneUbicacion.setEditable(false);
        ScrollUbicacion.setViewportView(PaneUbicacion);

        getContentPane().add(ScrollUbicacion, new org.netbeans.lib.awtextra.AbsoluteConstraints(560, 120, 300, 380));

        TxtTipos.setEditable(false);
        TxtTipos.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        TxtTipos.setText("Tipos que tiene el pokemon");
        getContentPane().add(TxtTipos, new org.netbeans.lib.awtextra.AbsoluteConstraints(710, 70, 190, 40));

        TxtAltura.setEditable(false);
        TxtAltura.setHorizontalAlignment(javax.swing.JTextField.CENTER);
        TxtAltura.setText("altura que tiene ");
        getContentPane().add(TxtAltura, new org.netbeans.lib.awtextra.AbsoluteConstraints(570, 70, 140, 40));

        TableMovimiento.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "Movimiento", "Metodo", "Nivel"
            }
        ));
        ScrollMovimiento.setViewportView(TableMovimiento);

        getContentPane().add(ScrollMovimiento, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, 300, 210));

        PanelDescripcion.setEditable(false);
        ScrollDescripcion.setViewportView(PanelDescripcion);

        getContentPane().add(ScrollDescripcion, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 260, 550, 240));

        TableEvolucion.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null}
            },
            new String [] {
                "Numero Pokemon", "Nombre Pokemon"
            }
        ));
        ScrollEvolucion.setViewportView(TableEvolucion);

        getContentPane().add(ScrollEvolucion, new org.netbeans.lib.awtextra.AbsoluteConstraints(860, 120, 200, 160));

        ProgressBar.setForeground(new java.awt.Color(51, 255, 51));
        ProgressBar.setMaximum(5);
        getContentPane().add(ProgressBar, new org.netbeans.lib.awtextra.AbsoluteConstraints(320, 10, 740, 20));

        TableALlernativo.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        ScrollAlternativo.setViewportView(TableALlernativo);

        getContentPane().add(ScrollAlternativo, new org.netbeans.lib.awtextra.AbsoluteConstraints(860, 280, 200, 220));
        getContentPane().add(LabelWallpaper, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 1070, 510));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void CmbIdiomaItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_CmbIdiomaItemStateChanged
        int lang = CmbIdioma.getSelectedIndex();

        if (lang == 0) {
            idioma = "es";
        } else if (lang == 1) {
            idioma = "en";
        } else if (lang == 2) {
            idioma = "ja";
        } else if (lang == 3) {
            idioma = "ko";
        }

        buscarEs();
        PanelDescripcion.setText(css + descripciones.toString());
        PanelDescripcion.setCaretPosition(0);

    }//GEN-LAST:event_CmbIdiomaItemStateChanged

    private void BtnStpriteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_BtnStpriteActionPerformed
        cargarImg();
    }//GEN-LAST:event_BtnStpriteActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new Pokemon().setVisible(true));
    }

    public void cargarImg() {

        new SwingWorker<Icon, Void>() {
            @Override
            protected Icon doInBackground() throws Exception {
                String imgPokemon = "";

                if (shiny) {
                    imgPokemon = PShiny;
                    shiny = false;
                } else {
                    imgPokemon = PDefault;
                    shiny = true;
                }

                URL url = new URL(imgPokemon);
                BufferedImage img = ImageIO.read(url);
                Image scaledImg = img.getScaledInstance(BtnStprite.getWidth(), BtnStprite.getHeight(), Image.SCALE_SMOOTH);
                return new ImageIcon(scaledImg);
            }

            @Override
            protected void done() {
                try {
                    Icon icon = get();
                    BtnStprite.setIcon(icon);
                    BtnStprite.repaint();
                } catch (Exception e) {
                    e.printStackTrace();

                }
            }
        }.execute();

    }

    public void getImg() {
        try {
            URL urlPokemon = new URL("https://pokeapi.co/api/v2/pokemon/" + pokemonId);
            HttpURLConnection conPokemon = (HttpURLConnection) urlPokemon.openConnection();
            conPokemon.setRequestMethod("GET");

            BufferedReader inPokemon = new BufferedReader(new InputStreamReader(conPokemon.getInputStream()));
            StringBuilder contentPokemon = new StringBuilder();
            String inputLinePokemon;
            while ((inputLinePokemon = inPokemon.readLine()) != null) {
                contentPokemon.append(inputLinePokemon);
            }
            inPokemon.close();
            conPokemon.disconnect();

            JsonObject jsonPokemon = JsonParser.parseString(contentPokemon.toString()).getAsJsonObject();

            String defaultImg = jsonPokemon
                    .getAsJsonObject("sprites")
                    .getAsJsonObject("other")
                    .getAsJsonObject("official-artwork")
                    .get("front_default").getAsString();

            String shinyImg = jsonPokemon
                    .getAsJsonObject("sprites")
                    .getAsJsonObject("other")
                    .getAsJsonObject("official-artwork")
                    .get("front_shiny").getAsString();

            PDefault = defaultImg;
            PShiny = shinyImg;

            global.Frame().configureFrame(this, "Pokemón", PDefault);
            if (!PDefault.isBlank()) {
                cargarImg();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void buscar() {
        Thread hilo = new Thread(() -> {
            int intentos = 0;
            exito = false;

            while (intentos < 3 && !exito) {
                try {
                    intentos++;
                    URL urlPokemon = new URL("https://pokeapi.co/api/v2/pokemon/" + pokemonId);
                    HttpURLConnection conPokemon = (HttpURLConnection) urlPokemon.openConnection();
                    conPokemon.setRequestMethod("GET");

                    BufferedReader inPokemon = new BufferedReader(new InputStreamReader(conPokemon.getInputStream()));
                    StringBuilder contentPokemon = new StringBuilder();
                    String inputLinePokemon;
                    while ((inputLinePokemon = inPokemon.readLine()) != null) {
                        contentPokemon.append(inputLinePokemon);
                    }
                    inPokemon.close();
                    conPokemon.disconnect();

                    JsonObject jsonPokemon = JsonParser.parseString(contentPokemon.toString()).getAsJsonObject();

                    int id = jsonPokemon.get("id").getAsInt();
                    String nombre = capitalize(jsonPokemon.get("name").getAsString());

                    String idFormateado = String.format("%03d", id);

                    int pesoInt = jsonPokemon.get("weight").getAsInt();
                    int alturaInt = jsonPokemon.get("height").getAsInt();

                    String pesoString = String.format("%.1f kg", pesoInt / 10.0);
                    String alturaString = String.format("%.1f m", alturaInt / 10.0);

                    var typesArray = jsonPokemon.getAsJsonArray("types");

                    StringBuilder tiposBuilder = new StringBuilder();
                    for (int i = 0; i < typesArray.size(); i++) {
                        JsonObject typeEntry = typesArray.get(i).getAsJsonObject();
                        String typeName = typeEntry
                                .getAsJsonObject("type")
                                .get("name").getAsString();
                        tiposBuilder.append(capitalize(typeName));
                        if (i < typesArray.size() - 1) {
                            tiposBuilder.append(" / ");
                        }
                    }
                    String tipos = tiposBuilder.toString();

                    var moveArray = jsonPokemon.getAsJsonArray("moves");

                    movimiento.setRowCount(0);

                    List<String[]> eggMoves = new ArrayList<>();
                    List<String[]> levelUpMoves = new ArrayList<>();
                    List<String[]> otherMoves = new ArrayList<>();

                    for (int i = 0; i < moveArray.size(); i++) {
                        JsonObject moveEntry = moveArray.get(i).getAsJsonObject();

                        String moveName = capitalize(
                                moveEntry.getAsJsonObject("move")
                                        .get("name")
                                        .getAsString()
                                        .replace("-", " ")
                        );

                        var versionDetailsArray = moveEntry.getAsJsonArray("version_group_details");

                        if (versionDetailsArray.size() > 0) {
                            JsonObject versionDetail = versionDetailsArray.get(0).getAsJsonObject();
                            int level = versionDetail.get("level_learned_at").getAsInt();
                            String methodName = versionDetail
                                    .getAsJsonObject("move_learn_method")
                                    .get("name")
                                    .getAsString();

                            String levelStr = methodName.equals("level-up") ? "lvl " + level : "lvl -";

                            String[] row = new String[]{moveName, levelStr, methodName};

                            switch (methodName) {
                                case "egg":
                                    eggMoves.add(row);
                                    break;
                                case "level-up":
                                    levelUpMoves.add(new String[]{moveName, String.valueOf(level), methodName});
                                    break;
                                default:
                                    otherMoves.add(new String[]{moveName, "lvl -", methodName});
                                    break;
                            }
                        }
                    }

                    levelUpMoves.sort(Comparator.comparingInt(a -> Integer.parseInt(a[1])));

                    List<String[]> levelUpMovesFormatted = new ArrayList<>();
                    for (String[] move : levelUpMoves) {
                        int lvl = Integer.parseInt(move[1]);
                        String levelDisplay = lvl > 0 ? "lvl " + lvl : "lvl -";
                        levelUpMovesFormatted.add(new String[]{move[0], levelDisplay, move[2]});
                    }

                    for (String[] row : eggMoves) {
                        global.Table().addRowTable(movimiento, new String[][]{row});
                    }
                    for (String[] row : levelUpMovesFormatted) {
                        global.Table().addRowTable(movimiento, new String[][]{row});
                    }
                    for (String[] row : otherMoves) {
                        global.Table().addRowTable(movimiento, new String[][]{row});
                    }

                    javax.swing.SwingUtilities.invokeLater(() -> {

                        TxtNombre.setText(idFormateado + " - " + capitalize(nombre).replace("-", " "));
                        TxtPeso.setText("Peso: " + pesoString);
                        TxtTipos.setText(tipos);
                        TxtAltura.setText("Altura: " + alturaString);
                    });

                    exito = true;

                } catch (Exception e) {
                    System.err.println("Error al consultar API (intento " + intentos + "): " + e.getMessage());
                    if (intentos < 3) {
                        try {
                            Thread.sleep(1500);
                        } catch (InterruptedException ex) {
                            ex.printStackTrace();
                        }
                    }
                }
            }

            if (!exito) {
                javax.swing.SwingUtilities.invokeLater(() -> {
                    TxtNombre.setText("Error en la Api");
                    TxtPeso.setText("");
                    TxtTipos.setText("Intente de nuevo");
                    TxtAltura.setText("");
                });
            }
            if (exito) {
                ProgressBar.setValue(0);
            }
        });

        hilo.start();
    }

    public void buscarEs() {
        try {

            URL urlSpecies = new URL("https://pokeapi.co/api/v2/pokemon-species/" + pokemonId);
            HttpURLConnection conSpecies = (HttpURLConnection) urlSpecies.openConnection();
            conSpecies.setRequestMethod("GET");

            BufferedReader inSpecies = new BufferedReader(new InputStreamReader(conSpecies.getInputStream()));
            StringBuilder contentSpecies = new StringBuilder();
            String inputLineSpecies;
            while ((inputLineSpecies = inSpecies.readLine()) != null) {
                contentSpecies.append(inputLineSpecies);
            }
            inSpecies.close();
            conSpecies.disconnect();

            JsonObject speciesJson = JsonParser.parseString(contentSpecies.toString()).getAsJsonObject();

            var namesArray = speciesJson.getAsJsonArray("names");
            for (int i = 0; i < namesArray.size(); i++) {
                JsonObject nameEntry = namesArray.get(i).getAsJsonObject();
                String lang = nameEntry.getAsJsonObject("language").get("name").getAsString();
                if ("es".equals(lang)) {
                    nombre = capitalize(nameEntry.get("name").getAsString());
                    break;
                }
            }

            var flavorArray = speciesJson.getAsJsonArray("flavor_text_entries");
            descripciones = new StringBuilder();

            for (int i = 0; i < flavorArray.size(); i++) {
                JsonObject flavorEntry = flavorArray.get(i).getAsJsonObject();
                String lang = flavorEntry.getAsJsonObject("language").get("name").getAsString();
                if (idioma.equals(lang)) {
                    String texto = flavorEntry.get("flavor_text").getAsString()
                            .replace("\n", " ")
                            .replace("\f", " ");
                    String version = flavorEntry.getAsJsonObject("version").get("name").getAsString().replace("-", " ");

                    String des = "<h2>Pokémon " + version + "</h2>\n<p>" + texto + "</p>";

                    descripciones.append(des);
                }
            }

            if (descripciones.length() > 0) {
                descripciones.setLength(descripciones.length() - 1);
            }

            if (descripciones.length() == 0) {
                descripciones.append("<h1>Descripción no disponible en el idioma \"" + idioma.toUpperCase() + "\"</h1>");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void cargarPokemonForma(int idForma) {
        new Thread(() -> {
            try {

                shiny = false;
                URL urlPokemon = new URL("https://pokeapi.co/api/v2/pokemon/" + idForma);
                HttpURLConnection conPokemon = (HttpURLConnection) urlPokemon.openConnection();
                conPokemon.setRequestMethod("GET");

                BufferedReader inPokemon = new BufferedReader(new InputStreamReader(conPokemon.getInputStream()));
                StringBuilder contentPokemon = new StringBuilder();
                String inputLinePokemon;
                while ((inputLinePokemon = inPokemon.readLine()) != null) {
                    contentPokemon.append(inputLinePokemon);
                }
                inPokemon.close();
                conPokemon.disconnect();

                ProgressBar.setValue(2);

                JsonObject jsonPokemon = JsonParser.parseString(contentPokemon.toString()).getAsJsonObject();

                String nombreForma = capitalize(jsonPokemon.get("name").getAsString());

                ProgressBar.setValue(3);

                JsonObject speciesObj = jsonPokemon.getAsJsonObject("species");
                String urlSpecies = speciesObj.get("url").getAsString();

                HttpURLConnection conSpecies = (HttpURLConnection) new URL(urlSpecies).openConnection();
                conSpecies.setRequestMethod("GET");

                BufferedReader inSpecies = new BufferedReader(new InputStreamReader(conSpecies.getInputStream()));
                StringBuilder contentSpecies = new StringBuilder();
                String inputLineSpecies;
                while ((inputLineSpecies = inSpecies.readLine()) != null) {
                    contentSpecies.append(inputLineSpecies);
                }
                inSpecies.close();
                conSpecies.disconnect();

                JsonObject speciesJson = JsonParser.parseString(contentSpecies.toString()).getAsJsonObject();

                String nombreBonito = "";
                for (var nameEntry : speciesJson.getAsJsonArray("names")) {
                    JsonObject obj = nameEntry.getAsJsonObject();
                    if (obj.getAsJsonObject("language").get("name").getAsString().equals("es")) {
                        nombreBonito = obj.get("name").getAsString();
                        break;
                    }
                }

                nombreBonito = capitalize(nombreForma).replace("-", " ");

                ProgressBar.setValue(4);

                double altura = jsonPokemon.get("height").getAsDouble() / 10.0;
                double peso = jsonPokemon.get("weight").getAsDouble() / 10.0;

                var typesArray = jsonPokemon.getAsJsonArray("types");
                String tipos = "";
                for (int i = 0; i < typesArray.size(); i++) {
                    String typeName = typesArray.get(i).getAsJsonObject().getAsJsonObject("type").get("name").getAsString();
                    tipos += capitalize(typeName);
                    if (i < typesArray.size() - 1) {
                        tipos += " / ";
                    }
                }

                nombreFinal = String.format("%03d - %s", pokemonId, nombreBonito);
                final String alturaStr = String.format("%.1f m", altura);
                final String pesoStr = String.format("%.1f kg", peso);
                final String tiposFinal = tipos;

                ProgressBar.setValue(5);

                javax.swing.SwingUtilities.invokeLater(() -> {
                    TxtNombre.setText(nombreFinal);
                    TxtAltura.setText("Altura: " + alturaStr);
                    TxtPeso.setText("Peso: " + pesoStr);
                    TxtTipos.setText(tiposFinal);

                    cargarImg();
                    ProgressBar.setValue(0);
                });

            } catch (Exception e) {
                e.printStackTrace();
                javax.swing.SwingUtilities.invokeLater(() -> {
                    TxtNombre.setText("Error al cargar forma.");
                    TxtAltura.setText("");
                    TxtPeso.setText("");
                    TxtTipos.setText("");
                    ProgressBar.setValue(0);
                });
            }
        }).start();
    }

    public List<String> obtenerFormas(int PokeId) {
        List<String> formas = new ArrayList<>();
        try {
            URL urlSpecies = new URL("https://pokeapi.co/api/v2/pokemon-species/" + PokeId);
            HttpURLConnection conSpecies = (HttpURLConnection) urlSpecies.openConnection();
            conSpecies.setRequestMethod("GET");

            BufferedReader inSpecies = new BufferedReader(new InputStreamReader(conSpecies.getInputStream()));
            StringBuilder contentSpecies = new StringBuilder();
            String inputLineSpecies;
            while ((inputLineSpecies = inSpecies.readLine()) != null) {
                contentSpecies.append(inputLineSpecies);
            }
            inSpecies.close();
            conSpecies.disconnect();

            JsonObject speciesJson = JsonParser.parseString(contentSpecies.toString()).getAsJsonObject();
            var varietiesArray = speciesJson.getAsJsonArray("varieties");

            for (int i = 0; i < varietiesArray.size(); i++) {
                JsonObject varietyEntry = varietiesArray.get(i).getAsJsonObject();
                JsonObject pokemonObj = varietyEntry.getAsJsonObject("pokemon");

                if (pokemonObj.has("url") && !pokemonObj.get("url").isJsonNull()) {
                    String url = pokemonObj.get("url").getAsString();
                    String[] split = url.split("/");
                    String forma = split[split.length - 1].isEmpty() ? split[split.length - 2] : split[split.length - 1];
                    formas.add(forma);
                }
            }
        } catch (Exception e) {
            System.err.println("Error al obtener formas: " + e.getMessage());
        }
        return formas;
    }

    public List<String> obtenerNombresBonitosDeFormas(List<String> idsFormas) {
        List<String> nombresBonitos = new ArrayList<>();

        for (String id : idsFormas) {
            try {
                URL url = new URL("https://pokeapi.co/api/v2/pokemon/" + id);
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");

                BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) {
                    response.append(line);
                }
                in.close();
                connection.disconnect();

                JsonObject jsonPokemon = JsonParser.parseString(response.toString()).getAsJsonObject();

                String nombreIngles = jsonPokemon.get("name").getAsString();

                JsonObject speciesObj = jsonPokemon.getAsJsonObject("species");
                String especieUrl = speciesObj.get("url").getAsString();

                URL urlSpecies = new URL(especieUrl);
                HttpURLConnection conSpecies = (HttpURLConnection) urlSpecies.openConnection();
                conSpecies.setRequestMethod("GET");

                BufferedReader inSpecies = new BufferedReader(new InputStreamReader(conSpecies.getInputStream()));
                StringBuilder responseSpecies = new StringBuilder();
                String lineSpecies;
                while ((lineSpecies = inSpecies.readLine()) != null) {
                    responseSpecies.append(lineSpecies);
                }
                inSpecies.close();
                conSpecies.disconnect();

                JsonObject speciesJson = JsonParser.parseString(responseSpecies.toString()).getAsJsonObject();

                var namesArray = speciesJson.getAsJsonArray("names");
                String nombreBonito = null;
                for (int i = 0; i < namesArray.size(); i++) {
                    JsonObject nameEntry = namesArray.get(i).getAsJsonObject();
                    String lang = nameEntry.getAsJsonObject("language").get("name").getAsString();
                    if ("es".equals(lang)) {
                        nombreBonito = nameEntry.get("name").getAsString();
                        break;
                    }
                }

                nombreBonito = capitalize(nombreIngles).replace("-", " ");

                nombresBonitos.add(nombreBonito);

            } catch (Exception e) {
                System.err.println("Error al obtener nombre bonito para ID " + id + ": " + e.getMessage());
                nombresBonitos.add("Forma desconocida (" + id + ")");
            }
        }

        return nombresBonitos;
    }

    public void formas() {

        formas = obtenerFormas(pokemonId);

        if (String.valueOf(pokemonId).equals(formas.get(0))) {

            List<String> nombresBonitos = obtenerNombresBonitosDeFormas(formas);

            formaAlternativa.setRowCount(0);
            for (int i = 0; i < formas.size(); i++) {
                global.Table().addRowTable(formaAlternativa, new String[][]{{formas.get(i), nombresBonitos.get(i)}});
            }

        }

    }

    public void evoluciones() {

        if (lineaEvolutiva.getRowCount() != 0) {
            return;
        }

        try {
            URL urlSpecies = new URL("https://pokeapi.co/api/v2/pokemon-species/" + pokemonId);
            HttpURLConnection conSpecies = (HttpURLConnection) urlSpecies.openConnection();
            conSpecies.setRequestMethod("GET");

            BufferedReader inSpecies = new BufferedReader(new InputStreamReader(conSpecies.getInputStream()));
            StringBuilder contentSpecies = new StringBuilder();
            String inputLineSpecies;
            while ((inputLineSpecies = inSpecies.readLine()) != null) {
                contentSpecies.append(inputLineSpecies);
            }
            inSpecies.close();
            conSpecies.disconnect();

            JsonObject speciesJson = JsonParser.parseString(contentSpecies.toString()).getAsJsonObject();
            String evolutionUrl = speciesJson.getAsJsonObject("evolution_chain").get("url").getAsString();

            URL urlEvolutions = new URL(evolutionUrl);
            HttpURLConnection conEvolutions = (HttpURLConnection) urlEvolutions.openConnection();
            conEvolutions.setRequestMethod("GET");

            BufferedReader inEvolutions = new BufferedReader(new InputStreamReader(conEvolutions.getInputStream()));
            StringBuilder contentEvolutions = new StringBuilder();
            String inputLineEvolutions;
            while ((inputLineEvolutions = inEvolutions.readLine()) != null) {
                contentEvolutions.append(inputLineEvolutions);
            }
            inEvolutions.close();
            conEvolutions.disconnect();

            JsonObject evolutionJson = JsonParser.parseString(contentEvolutions.toString()).getAsJsonObject();
            JsonObject chain = evolutionJson.getAsJsonObject("chain");

            evoluciones = new StringBuilder();

            lineaEvolutiva.setRowCount(0);
            agregarEvolucionesRecursivo(chain, nombre.toLowerCase());

            if (evoluciones.length() == 0) {
                evoluciones.append("No tiene evoluciones.");
            } else {
                evoluciones.setLength(evoluciones.length() - 1);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void agregarEvolucionesRecursivo(JsonObject chain, String actualPokemon) {
        JsonObject species = chain.getAsJsonObject("species");
        String nombreEvo = species.get("name").getAsString();
        String urlSpecies = species.get("url").getAsString();

        int numero = obtenerIdDesdeUrl(urlSpecies);

        global.Table().addRowTable(lineaEvolutiva, new String[][]{{String.format("%03d", numero), capitalize(nombreEvo)}});

        var evolvesTo = chain.getAsJsonArray("evolves_to");
        for (int i = 0; i < evolvesTo.size(); i++) {
            JsonObject next = evolvesTo.get(i).getAsJsonObject();
            agregarEvolucionesRecursivo(next, actualPokemon);
        }
    }

    private static int obtenerIdDesdeUrl(String url) {
        try {
            HttpURLConnection con = (HttpURLConnection) new URL(url).openConnection();
            con.setRequestMethod("GET");

            BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
            StringBuilder content = new StringBuilder();
            String inputLine;
            while ((inputLine = in.readLine()) != null) {
                content.append(inputLine);
            }
            in.close();
            con.disconnect();

            JsonObject json = JsonParser.parseString(content.toString()).getAsJsonObject();
            return json.get("id").getAsInt();
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    public void ubicaciones() {
        try {
            URL urlUbicaciones = new URL("https://pokeapi.co/api/v2/pokemon/" + pokemonId + "/encounters");
            HttpURLConnection conUbicaciones = (HttpURLConnection) urlUbicaciones.openConnection();
            conUbicaciones.setRequestMethod("GET");

            BufferedReader inUbicaciones = new BufferedReader(new InputStreamReader(conUbicaciones.getInputStream()));
            StringBuilder contentUbicaciones = new StringBuilder();
            String inputLineUbicaciones;
            while ((inputLineUbicaciones = inUbicaciones.readLine()) != null) {
                contentUbicaciones.append(inputLineUbicaciones);
            }
            inUbicaciones.close();
            conUbicaciones.disconnect();

            ubicaciones = new StringBuilder();
            var ubicacionesArray = JsonParser.parseString(contentUbicaciones.toString()).getAsJsonArray();

            StringBuilder ubiHtmlBuilder = new StringBuilder();

            for (int i = 0; i < ubicacionesArray.size(); i++) {
                JsonObject loc = ubicacionesArray.get(i).getAsJsonObject();
                String lugar = loc.getAsJsonObject("location_area").get("name").getAsString().replace("-", " ");

                if (lugar.isBlank()) {
                    continue;
                }

                ubiHtmlBuilder.append("<h3>").append(capitalize(lugar)).append("</h3>\n");

                var detalles = loc.getAsJsonArray("version_details");

                for (int j = 0; j < detalles.size(); j++) {
                    JsonObject detalle = detalles.get(j).getAsJsonObject();
                    String version = detalle.getAsJsonObject("version").get("name").getAsString();

                    Set<String> uniqueMethods = new HashSet<>();

                    var encounterDetails = detalle.getAsJsonArray("encounter_details");
                    for (int k = 0; k < encounterDetails.size(); k++) {
                        JsonObject metodo = encounterDetails.get(k).getAsJsonObject();
                        String metodoNombre = metodo.getAsJsonObject("method").get("name").getAsString();
                        uniqueMethods.add(capitalize(metodoNombre).replace("-", " "));
                    }

                    ubiHtmlBuilder.append("<p>").append("(").append(capitalize(version).replace("-", " ")).append(") ");
                    boolean firstMethod = true;
                    for (String method : uniqueMethods) {
                        if (!firstMethod) {
                            ubiHtmlBuilder.append("<br>").append(capitalize(version).replace("-", " "));
                        }
                        ubiHtmlBuilder.append("Método - ").append(method);
                        firstMethod = false;
                    }
                    ubiHtmlBuilder.append("</p>\n");
                }
            }

            ubicaciones.append(ubiHtmlBuilder.toString());

            if (ubicaciones.length() == 0) {
                ubicaciones.append("<h1>No se registran ubicaciones.</h1>");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static String capitalize(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton BtnStprite;
    private javax.swing.JComboBox<String> CmbIdioma;
    private javax.swing.JLabel LabelWallpaper;
    private javax.swing.JTextPane PaneUbicacion;
    private javax.swing.JTextPane PanelDescripcion;
    private javax.swing.JProgressBar ProgressBar;
    private javax.swing.JScrollPane ScrollAlternativo;
    private javax.swing.JScrollPane ScrollDescripcion;
    private javax.swing.JScrollPane ScrollEvolucion;
    private javax.swing.JScrollPane ScrollMovimiento;
    private javax.swing.JScrollPane ScrollUbicacion;
    private javax.swing.JTable TableALlernativo;
    private javax.swing.JTable TableEvolucion;
    private javax.swing.JTable TableMovimiento;
    private javax.swing.JTextField TxtAltura;
    private javax.swing.JTextField TxtNombre;
    private javax.swing.JTextField TxtPeso;
    private javax.swing.JTextField TxtTipos;
    // End of variables declaration//GEN-END:variables
}
