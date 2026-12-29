/*
 * AudioClip.java
 *
 * Stand-in for java.applet.AudioClip, which was removed in Java 26.
 */

package FinalProject;

import java.io.DataInputStream;
import java.util.HashMap;
import javax.sound.sampled.*;

public class AudioClip
{
    private static final HashMap<String, AudioClip> loaded = new HashMap<String, AudioClip>();
    
    private AudioFormat format;
    private byte[] data;
    private Clip clip; //the most recent playing of this sound
    
    /** Loads a sound such as "Music/jump.wav", or returns it if it was already loaded */
    public static synchronized AudioClip load(String name)
    {
        AudioClip sound = loaded.get(name);
        if (sound == null)
        {
            sound = new AudioClip(name);
            loaded.put(name, sound);
        }
        return sound;
    }
    
    private AudioClip(String name)
    {
        try (AudioInputStream in = AudioSystem.getAudioInputStream(AudioClip.class.getResource("/" + name)))
        {
            format = in.getFormat();
            data = new byte[(int) in.getFrameLength() * format.getFrameSize()];
            new DataInputStream(in).readFully(data);
        }catch(Exception e){System.out.println("Could not load " + name + ": " + e);}
    }
    
    public void play()
    {
        start(0);
    }
    
    public void loop()
    {
        start(Clip.LOOP_CONTINUOUSLY);
    }
    
    //opens a new Clip every time, because restarting an old one often plays nothing
    private void start(int loops)
    {
        try{
            final Clip c = AudioSystem.getClip();
            c.addLineListener(new LineListener() {
                public void update(LineEvent e)
                {
                    if (e.getType() == LineEvent.Type.STOP)
                        c.close();
                }
            });
            c.open(format, data, 0, data.length);
            c.loop(loops);
            clip = c;
        }catch(Exception e){System.out.println("Could not play sound: " + e);} //e.g. no speakers
    }
    
    public void stop()
    {
        if (clip != null)
            clip.close();
    }
}
