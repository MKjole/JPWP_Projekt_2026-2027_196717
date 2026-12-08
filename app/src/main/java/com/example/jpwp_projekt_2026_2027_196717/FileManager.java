package com.example.jpwp_projekt_2026_2027_196717;

import android.content.Context;
import org.json.JSONObject;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;

public class FileManager {
    private static final String SAVE_FILE_NAME = "greenout_save.json";

    public static boolean saveGame(Context context, GameState state) {
        try {
            JSONObject json = state.toJSONObject();
            String jsonString = json.toString();
            FileOutputStream fos = context.openFileOutput(SAVE_FILE_NAME, Context.MODE_PRIVATE);
            fos.write(jsonString.getBytes());
            fos.close();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static GameState loadGame(Context context) {
        try {
            FileInputStream fis = context.openFileInput(SAVE_FILE_NAME);
            InputStreamReader isr = new InputStreamReader(fis);
            StringBuilder sb = new StringBuilder();
            char[] buffer = new char[1024];
            int length;
            while ((length = isr.read(buffer)) > 0) {
                sb.append(buffer, 0, length);
            }
            isr.close();
            fis.close();

            JSONObject json = new JSONObject(sb.toString());
            return GameState.fromJSONObject(json);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static boolean hasSaveGame(Context context) {
        try {
            FileInputStream fis = context.openFileInput(SAVE_FILE_NAME);
            fis.close();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static void deleteSaveGame(Context context) {
        try {
            context.deleteFile(SAVE_FILE_NAME);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
