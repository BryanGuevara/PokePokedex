package ventanas;

import com.google.gson.*;
import java.io.*;
import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;

public class Generar {

    private static final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private static final Map<String, JsonObject> cache = new HashMap<>();
    private static final Map<String, String> cacheHabilidades = new HashMap<>();

    private static final Map<String, String> tiposES = Map.ofEntries(
            Map.entry("normal", "#Normal"),
            Map.entry("fire", "#Fuego"),
            Map.entry("water", "#Agua"),
            Map.entry("grass", "#Planta"),
            Map.entry("electric", "#Eléctrico"),
            Map.entry("ice", "#Hielo"),
            Map.entry("fighting", "#Lucha"),
            Map.entry("poison", "#Veneno"),
            Map.entry("ground", "#Tierra"),
            Map.entry("flying", "#Volador"),
            Map.entry("psychic", "#Psíquico"),
            Map.entry("bug", "#Bicho"),
            Map.entry("rock", "#Roca"),
            Map.entry("ghost", "#Fantasma"),
            Map.entry("dragon", "#Dragón"),
            Map.entry("dark", "#Siniestro"),
            Map.entry("steel", "#Acero"),
            Map.entry("fairy", "#Hada")
    );

    public static void main(String[] args) {

        File escritorio = new File(System.getProperty("user.home"), "Desktop");
        File carpetaFormas = new File(escritorio, "Formas Alternativas");
        carpetaFormas.mkdirs();

        int[][] generaciones = {
                {1,151},{152,251},{252,386},{387,493},
                {494,649},{650,721},{722,809},{810,905},{906,1025}
        };

        for (int g = 0; g < generaciones.length; g++) {

            int inicio = generaciones[g][0];
            int fin = generaciones[g][1];

            File carpetaGen = new File(escritorio, (g+1) + "° Generación");
            carpetaGen.mkdirs();

            for (int id = inicio; id <= fin; id++) {
                try {
                    generarPokemon(id, carpetaGen, carpetaFormas);
                    System.out.println("✔ " + id);
                } catch (Exception e) {
                    System.out.println("✖ Error en " + id + ": " + e.getMessage());
                }
            }
        }
    }

    private static void generarPokemon(int id, File carpetaGen, File carpetaFormas) throws Exception {

        JsonObject poke = getJson("https://pokeapi.co/api/v2/pokemon/" + id);
        JsonObject species = getJson("https://pokeapi.co/api/v2/pokemon-species/" + id);

        String nombre = capitalize(obtenerNombre(species, "es",
                poke.get("name").getAsString()));

        String idFmt = String.format("%03d", id);

        String img = poke.getAsJsonObject("sprites")
                .getAsJsonObject("other")
                .getAsJsonObject("official-artwork")
                .get("front_default").getAsString();

        List<String> tipos = obtenerTipos(poke);

        String genero = obtenerGenero(species);

        List<String> habilidades = obtenerHabilidades(poke);

        Map<String,Integer> stats = obtenerStats(poke);

        List<String[]> movimientos = obtenerMovimientos(poke);

        List<String[]> evoluciones = obtenerEvoluciones(species);

        List<String[]> formas = obtenerFormas(species);

        String descES = obtenerDescripcion(species,"es");
        String descEN = obtenerDescripcion(species,"en");

        File salida = new File(carpetaGen, idFmt + " " + nombre + ".md");

        try(PrintWriter w = new PrintWriter(salida, StandardCharsets.UTF_8)){

            w.println("# " + nombre + " - " + idFmt);
            w.println("![](" + img + ")\n");

            w.println("## Información General");
            w.println("- **Tipos:** " + String.join(", ", tipos));
            w.println("- **Género:** " + genero);
            w.println("- **Habilidades:** " + String.join(", ", habilidades));

            w.println("- **Línea evolutiva:**");
            for(String[] evo : evoluciones){
                w.println("    - [[" + evo[0] + " " + evo[1] + "#" 
                        + evo[1] + " - " + evo[0] + "|" + evo[1] + "]]");
            }

            w.println("- **Formas alternativas:**");
            if(formas.isEmpty()){
                w.println("    - No posee variantes.");
            } else {
                for(String[] f : formas){
                    String nombreForma = f[1];
                    w.println("    - [[" + idFmt + " " + nombreForma + "#" 
                            + nombreForma + " - " + idFmt + "|" 
                            + nombreForma + "]]");
                    generarForma(f[0], nombreForma, idFmt, carpetaFormas);
                }
            }

            w.println("\n## Descripción\n");
            w.println("> **Español**");
            w.println(descES.isBlank()? "No disponible." : descES);
            w.println("\n> **English**");
            w.println(descEN.isBlank()? "Not available." : descEN);

            w.println("\n# Estadísticas Base");
            w.println("| Estadística | Valor |");
            w.println("|-------------|-------|");
            stats.forEach((k,v)-> w.println("| "+formatoStat(k)+" | "+v+" |"));

            w.println("\n# Movimientos");
            w.println("| Movimiento | Método | Nivel |");
            w.println("|------------|--------|-------|");
            for(String[] m : movimientos){
                w.println("| "+m[0]+" | "+m[1]+" | "+m[2]+" |");
            }
        }
    }

    private static void generarForma(String url, String nombreForma, String idBase, File carpetaFormas) throws Exception{

        JsonObject poke = getJson(url);
        String img = poke.getAsJsonObject("sprites")
                .getAsJsonObject("other")
                .getAsJsonObject("official-artwork")
                .get("front_default").getAsString();

        List<String> tipos = obtenerTipos(poke);
        Map<String,Integer> stats = obtenerStats(poke);

        File salida = new File(carpetaFormas, idBase+" "+nombreForma+".md");

        try(PrintWriter w = new PrintWriter(salida, StandardCharsets.UTF_8)){

            w.println("# " + nombreForma + " - " + idBase);
            w.println("![](" + img + ")\n");

            w.println("## Información General");
            w.println("- **Número Base:** [[" + idBase + "]]");
            w.println("- **Tipos:** " + String.join(", ", tipos));

            w.println("\n# Estadísticas Base");
            w.println("| Estadística | Valor |");
            w.println("|-------------|-------|");
            stats.forEach((k,v)-> w.println("| "+formatoStat(k)+" | "+v+" |"));
        }
    }

    // ================= HELPERS =================

    private static List<String> obtenerTipos(JsonObject poke){
        List<String> tipos = new ArrayList<>();
        poke.getAsJsonArray("types").forEach(t->{
            String tipo = t.getAsJsonObject()
                    .getAsJsonObject("type")
                    .get("name").getAsString();
            tipos.add(tiposES.getOrDefault(tipo, capitalize(tipo)));
        });
        return tipos;
    }

    private static String obtenerGenero(JsonObject species){
        int rate = species.get("gender_rate").getAsInt();
        if(rate==-1) return "Sin género";
        double f = rate*12.5;
        return "♂ "+(100-f)+"% | ♀ "+f+"%";
    }

    private static List<String> obtenerHabilidades(JsonObject poke){
        List<String> habilidades = new ArrayList<>();
        poke.getAsJsonArray("abilities").forEach(a->{
            JsonObject obj=a.getAsJsonObject();
            String url=obj.getAsJsonObject("ability").get("url").getAsString();
            String nombre=traducirHabilidad(url);
            if(obj.get("is_hidden").getAsBoolean())
                nombre+=" (oculta)";
            habilidades.add(nombre);
        });
        return habilidades;
    }

    private static Map<String,Integer> obtenerStats(JsonObject poke){
        Map<String,Integer> stats=new LinkedHashMap<>();
        poke.getAsJsonArray("stats").forEach(s->{
            JsonObject o=s.getAsJsonObject();
            stats.put(o.getAsJsonObject("stat").get("name").getAsString(),
                    o.get("base_stat").getAsInt());
        });
        return stats;
    }

    private static List<String[]> obtenerFormas(JsonObject species){
        List<String[]> formas=new ArrayList<>();
        for(var v: species.getAsJsonArray("varieties")){
            JsonObject obj=v.getAsJsonObject();
            if(!obj.get("is_default").getAsBoolean()){
                JsonObject p=obj.getAsJsonObject("pokemon");
                formas.add(new String[]{
                        p.get("url").getAsString(),
                        capitalize(p.get("name").getAsString().replace("-"," "))
                });
            }
        }
        return formas;
    }

    private static List<String[]> obtenerEvoluciones(JsonObject species) throws Exception{
        List<String[]> linea=new ArrayList<>();
        JsonObject evoJson=getJson(species.getAsJsonObject("evolution_chain")
                .get("url").getAsString());
        recorrerEvo(evoJson.getAsJsonObject("chain"),linea);
        return linea;
    }

    private static void recorrerEvo(JsonObject chain,List<String[]> lista){
        JsonObject sp=chain.getAsJsonObject("species");
        int id=extraerId(sp.get("url").getAsString());
        lista.add(new String[]{String.format("%03d",id),
                capitalize(sp.get("name").getAsString())});
        for(var e: chain.getAsJsonArray("evolves_to"))
            recorrerEvo(e.getAsJsonObject(),lista);
    }

    private static int extraerId(String url){
        String[] s=url.split("/");
        for(int i=s.length-1;i>=0;i--)
            try{return Integer.parseInt(s[i]);}catch(Exception ignore){}
        return 0;
    }

    private static List<String[]> obtenerMovimientos(JsonObject poke){
        List<String[]> lista=new ArrayList<>();
        for(var mv: poke.getAsJsonArray("moves")){
            JsonObject m=mv.getAsJsonObject();
            String nombre=capitalize(m.getAsJsonObject("move")
                    .get("name").getAsString().replace("-"," "));
            JsonArray detalles=m.getAsJsonArray("version_group_details");
            if(detalles.size()==0) continue;
            JsonObject d=detalles.get(0).getAsJsonObject();
            int lvl=d.get("level_learned_at").getAsInt();
            String metodo=d.getAsJsonObject("move_learn_method")
                    .get("name").getAsString();
            String forma=switch(metodo){
                case "level-up"->"Nivel";
                case "machine"->"MT/MO";
                case "tutor"->"Tutor";
                case "egg"->"Huevo";
                default->capitalize(metodo);
            };
            lista.add(new String[]{nombre,forma,lvl==0?"-":String.valueOf(lvl)});
        }
        return lista;
    }

    private static String traducirHabilidad(String url){
        try{
            if(cacheHabilidades.containsKey(url))
                return cacheHabilidades.get(url);
            JsonObject ability=getJson(url);
            for(var n: ability.getAsJsonArray("names")){
                JsonObject o=n.getAsJsonObject();
                if(o.getAsJsonObject("language")
                        .get("name").getAsString().equals("es")){
                    String nombre=o.get("name").getAsString();
                    cacheHabilidades.put(url,nombre);
                    return nombre;
                }
            }
        }catch(Exception ignored){}
        return "Desconocida";
    }

    private static JsonObject getJson(String url) throws Exception{
        if(cache.containsKey(url)) return cache.get(url);
        HttpRequest request=HttpRequest.newBuilder()
                .uri(URI.create(url)).GET().build();
        HttpResponse<String> response=
                client.send(request,HttpResponse.BodyHandlers.ofString());
        if(response.statusCode()!=200)
            throw new RuntimeException("HTTP "+response.statusCode());
        JsonObject json=JsonParser.parseString(response.body()).getAsJsonObject();
        cache.put(url,json);
        return json;
    }

    private static String obtenerNombre(JsonObject species,String lang,String fallback){
        for(var n: species.getAsJsonArray("names")){
            JsonObject o=n.getAsJsonObject();
            if(o.getAsJsonObject("language")
                    .get("name").getAsString().equals(lang))
                return o.get("name").getAsString();
        }
        return fallback;
    }

    private static String obtenerDescripcion(JsonObject species,String lang){
        for(var f: species.getAsJsonArray("flavor_text_entries")){
            JsonObject o=f.getAsJsonObject();
            if(o.getAsJsonObject("language")
                    .get("name").getAsString().equals(lang))
                return o.get("flavor_text").getAsString()
                        .replace("\n"," ").replace("\f"," ");
        }
        return "";
    }

    private static String formatoStat(String s){
        return switch(s){
            case "hp"->"PS";
            case "attack"->"Ataque";
            case "defense"->"Defensa";
            case "speed"->"Velocidad";
            case "special-attack"->"Ataque Esp.";
            case "special-defense"->"Defensa Esp.";
            default->s;
        };
    }

    private static String capitalize(String s){
        if(s==null||s.isEmpty()) return s;
        return s.substring(0,1).toUpperCase()+s.substring(1);
    }
}