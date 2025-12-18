package ge.gtu.serialize;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;


public class SaveInfo {
    public static void save(String info, int saveSlot) throws Exception{
        if(info.isEmpty()) return;
        FileOutputStream fileOutputStream = new FileOutputStream("save" + saveSlot + ".sav");
        ObjectOutputStream objectOutputStream = new ObjectOutputStream(fileOutputStream);
        objectOutputStream.writeObject(info);
        objectOutputStream.flush();
        objectOutputStream.close();
    }
    public static String load(int saveSlot) throws Exception {
        FileInputStream fileInputStream = new FileInputStream("save" + saveSlot + ".sav");
        ObjectInputStream objectInputStream = new ObjectInputStream(fileInputStream);
        String loadedInfo = (String) objectInputStream.readObject();
        objectInputStream.close();
        return loadedInfo;
    }
}
