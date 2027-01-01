package dev.aurora.lyrics;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ShortBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javazoom.jl.decoder.Bitstream;
import javazoom.jl.decoder.Decoder;
import javazoom.jl.decoder.Header;
import javazoom.jl.decoder.JavaLayerException;
import javazoom.jl.decoder.SampleBuffer;
import org.lwjgl.system.MemoryUtil;

/** MP3 decoding with the JLayer library. */
final class Mp3 {
    private Mp3() {}

    /** Longest song that is decoded, in samples: about twelve minutes of stereo. */
    private static final int LIMIT = 44100 * 2 * 60 * 12;

    static Audio.Pcm decode(Path file) throws IOException {
        List<short[]> frames = new ArrayList<>();
        int total = 0, channels = 0, rate = 0;
        try (InputStream in = new BufferedInputStream(Files.newInputStream(file))) {
            Bitstream stream = new Bitstream(in);
            Decoder decoder = new Decoder();
            Header header;
            while (total < LIMIT && (header = stream.readFrame()) != null) {
                SampleBuffer out = (SampleBuffer) decoder.decodeFrame(header, stream);
                channels = out.getChannelCount();
                rate = out.getSampleFrequency();
                short[] frame = java.util.Arrays.copyOf(out.getBuffer(), out.getBufferLength());
                frames.add(frame);
                total += frame.length;
                stream.closeFrame();
            }
        } catch (JavaLayerException | RuntimeException ex) {
            // A damaged tail is common; play what was read.
            if (total == 0) throw new IOException("not an mp3: " + ex);
        }
        if (total == 0) return null;
        ShortBuffer samples = MemoryUtil.memAllocShort(total);
        for (short[] frame : frames) samples.put(frame);
        samples.flip();
        return new Audio.Pcm(samples, channels, rate, () -> MemoryUtil.memFree(samples));
    }
}
