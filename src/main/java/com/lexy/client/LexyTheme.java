package com.lexy.client;

import com.google.gson.*;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

/** Original seven-theme palette and robust, local-only profile snapshots. */
public final class LexyTheme {
    private LexyTheme() {}
    public record Palette(String name, int accent, int accentSoft, int background, int sidebar, int card, int border) {}
    // Lexy identity: deep red and electric blue accents on restrained dark surfaces.
    private static final Palette[] PALETTES = {
        new Palette("Lexy Pulse", 0xFFFF4058,0xFF183C68,0xFF08090D,0xFF10131B,0xFF191E2A,0xFF343C50),
        new Palette("Blue Shift", 0xFF4B9BFF,0xFF17365A,0xFF080A10,0xFF101722,0xFF192536,0xFF344A65),
        new Palette("Crimson", 0xFFFF5268,0xFF51202C,0xFF0B080B,0xFF181015,0xFF241820,0xFF50303C),
        new Palette("Duality", 0xFF6CAEFF,0xFF562638,0xFF090A0F,0xFF11141D,0xFF1B202D,0xFF3B4358),
        new Palette("Ember", 0xFFFF704F,0xFF4B2630,0xFF0D0909,0xFF1A1112,0xFF27191B,0xFF503438),
        new Palette("Glacier", 0xFF55C8FF,0xFF1D4260,0xFF070B10,0xFF101923,0xFF182735,0xFF344F68),
        new Palette("Nightfall", 0xFFE64D72,0xFF263B70,0xFF08090F,0xFF111321,0xFF1A1D30,0xFF3B3F61)
    };
    private static final Path ROOT=FabricLoader.getInstance().getConfigDir();
    private static final Path PREFS=ROOT.resolve("lexy-ui-v4.json");
    private static final Path PROFILES=ROOT.resolve("lexy-profiles");
    private static final Path MAIN=ROOT.resolve("lexy-client.json");
    public static int index=0;
    public static boolean customTitle=true, animate=true, dimBackground=true, showTooltips=true;
    public static final LinkedHashSet<String> favorites=new LinkedHashSet<>();
    public static String activeProfile="Default";
    public static Palette palette(){return PALETTES[Math.floorMod(index,PALETTES.length)];}
    public static Palette[] palettes(){return PALETTES.clone();}
    public static void next(){index=(index+1)%PALETTES.length;save();}
    public static void choose(int i){index=Math.floorMod(i,PALETTES.length);save();}
    public static void favorite(String name){if(!favorites.remove(name))favorites.add(name);save();}
    public static boolean isFavorite(String name){return favorites.contains(name);}
    private static void write(Path path,String data)throws IOException{
        Files.createDirectories(path.getParent());
        Path tmp=path.resolveSibling(path.getFileName()+".tmp");
        Files.writeString(tmp,data);
        try{Files.move(tmp,path,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}
        catch(AtomicMoveNotSupportedException ignored){Files.move(tmp,path,StandardCopyOption.REPLACE_EXISTING);}
    }
    private static JsonObject object(){
        JsonObject root=new JsonObject();root.addProperty("schema",4);root.addProperty("theme",index);
        root.addProperty("title",customTitle);root.addProperty("animate",animate);
        root.addProperty("dim",dimBackground);root.addProperty("tips",showTooltips);
        root.addProperty("activeProfile",activeProfile);
        JsonArray fav=new JsonArray();favorites.forEach(fav::add);root.add("favorites",fav);
        root.add("extras",LexyExtras.serialize());return root;
    }
    public static void save(){try{write(PREFS,new GsonBuilder().setPrettyPrinting().create().toJson(object()));}
        catch(IOException ex){System.err.println("[Lexy] UI preferences save failed: "+ex.getMessage());}}
    public static void load(){
        if(!Files.isRegularFile(PREFS))return;
        try{JsonObject json=JsonParser.parseString(Files.readString(PREFS)).getAsJsonObject();
            if(json.has("theme"))index=Math.floorMod(json.get("theme").getAsInt(),PALETTES.length);
            if(json.has("title"))customTitle=json.get("title").getAsBoolean();
            if(json.has("animate"))animate=json.get("animate").getAsBoolean();
            if(json.has("dim"))dimBackground=json.get("dim").getAsBoolean();
            if(json.has("tips"))showTooltips=json.get("tips").getAsBoolean();
            if(json.has("activeProfile"))activeProfile=json.get("activeProfile").getAsString();
            favorites.clear();if(json.has("favorites"))for(JsonElement e:json.getAsJsonArray("favorites"))if(e.isJsonPrimitive())favorites.add(e.getAsString());
            if(json.has("extras"))LexyExtras.read(json.getAsJsonObject("extras"));
        }catch(Exception ex){System.err.println("[Lexy] UI settings invalid; safe defaults retained: "+ex.getMessage());}
    }
    private static String safeName(String name){
        String s=name==null?"":name.trim().replaceAll("[^a-zA-Z0-9_-]","_");
        if(s.length()>24)s=s.substring(0,24);return s;
    }
    public static List<String> profiles(){
        try{Files.createDirectories(PROFILES);List<String> found=new ArrayList<>();
            try(var files=Files.list(PROFILES)){files.filter(p->p.getFileName().toString().endsWith(".json"))
                    .map(p->p.getFileName().toString().replaceFirst("\\.json$", ""))
                    .sorted().limit(100).forEach(found::add);}return found;
        }catch(IOException ex){return List.of();}
    }
    /** Saves a full snapshot of the current Lexy config and UI preferences in one profile JSON. */
    public static boolean saveProfile(String name){
        name=safeName(name);if(name.isEmpty())return false;
        try{LexyClient.save();JsonObject data=new JsonObject();data.addProperty("schema",4);
            data.add("ui",object());data.add("client",JsonParser.parseString(Files.readString(MAIN)));
            write(PROFILES.resolve(name+".json"),new GsonBuilder().setPrettyPrinting().create().toJson(data));
            activeProfile=name;save();return true;
        }catch(Exception ex){System.err.println("[Lexy] Save profile failed: "+ex);return false;}
    }
    public static boolean loadProfile(String name){
        name=safeName(name);if(name.isEmpty())return false;
        try{Path path=PROFILES.resolve(name+".json");JsonObject data=JsonParser.parseString(Files.readString(path)).getAsJsonObject();
            // Validate both trees before overwriting the active config.
            JsonObject target=data.getAsJsonObject("client");JsonObject ui=data.getAsJsonObject("ui");
            if(target==null||ui==null||!target.has("modules"))return false;
            write(MAIN,new GsonBuilder().setPrettyPrinting().create().toJson(target));
            write(PREFS,new GsonBuilder().setPrettyPrinting().create().toJson(ui));
            LexyClient.load();load();activeProfile=name;save();HudRenderer.invalidate();
            return true;
        }catch(Exception ex){System.err.println("[Lexy] Load profile failed: "+ex);return false;}
    }
    /** Delete one locally stored profile; never touches the active client configuration. */
    public static boolean deleteProfile(String name){
        name=safeName(name);
        if(name.isEmpty())return false;
        try{
            boolean deleted=Files.deleteIfExists(PROFILES.resolve(name+".json"));
            if(deleted&&activeProfile.equals(name)){activeProfile="Default";save();}
            return deleted;
        }catch(IOException ex){System.err.println("[Lexy] Profile deletion failed: "+ex.getMessage());return false;}
    }
    public static void resetUi(){index=0;animate=true;dimBackground=true;showTooltips=true;save();}
}