package dev.aurora.lyrics;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.ShortBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import org.lwjgl.openal.AL10;
import org.lwjgl.openal.AL11;
import org.lwjgl.stb.STBVorbis;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.system.libc.LibCStdlib;

/** Plays one .ogg or .mp3 file through the game's OpenAL device. */
final class Audio {
    private Audio() {}

    record Pcm(ShortBuffer samples, int channels, int rate, Runnable release) {
        void free() {
            release.run();
        }
    }

    private static int source, buffer;

    /** Slow; call off the render thread. Returns null if the file cannot be read as audio. */
    static Pcm decode(Path file) throws IOException {
        if (file.getFileName().toString().toLowerCase(java.util.Locale.ROOT).endsWith(".mp3")) return Mp3.decode(file);
        byte[] bytes = Files.readAllBytes(file);
        ByteBuffer data = MemoryUtil.memAlloc(bytes.length);
        try (MemoryStack stack = MemoryStack.stackPush()) {
            data.put(bytes).flip();
            IntBuffer channels = stack.mallocInt(1), rate = stack.mallocInt(1);
            ShortBuffer samples = STBVorbis.stb_vorbis_decode_memory(data, channels, rate);
            return samples == null ? null
                    : new Pcm(samples, channels.get(0), rate.get(0), () -> LibCStdlib.free(samples));
        } finally {
            MemoryUtil.memFree(data);
        }
    }

    /** Returns false when there is no sound device, so only the text runs. */
    static boolean play(Pcm pcm, float volume) {
        stop();
        try {
            AL10.alGetError();
        } catch (RuntimeException | LinkageError ex) {
            // The game itself could not open a sound device.
            return false;
        }
        buffer = AL10.alGenBuffers();
        AL10.alBufferData(buffer, pcm.channels() == 1 ? AL10.AL_FORMAT_MONO16 : AL10.AL_FORMAT_STEREO16,
                pcm.samples(), pcm.rate());
        source = AL10.alGenSources();
        AL10.alSourcei(source, AL10.AL_SOURCE_RELATIVE, AL10.AL_TRUE);
        AL10.alSource3f(source, AL10.AL_POSITION, 0, 0, 0);
        AL10.alSourcei(source, AL10.AL_BUFFER, buffer);
        volume(volume);
        AL10.alSourcePlay(source);
        if (AL10.alGetError() != AL10.AL_NO_ERROR) {
            stop();
            return false;
        }
        return true;
    }

    static void volume(float volume) {
        if (source != 0) AL10.alSourcef(source, AL10.AL_GAIN, volume);
    }

    static boolean playing() {
        return source != 0 && AL10.alGetSourcei(source, AL10.AL_SOURCE_STATE) == AL10.AL_PLAYING;
    }

    static float position() {
        return source == 0 ? 0 : AL10.alGetSourcef(source, AL11.AL_SEC_OFFSET);
    }

    static void stop() {
        if (source == 0) return;
        AL10.alSourceStop(source);
        AL10.alDeleteSources(source);
        AL10.alDeleteBuffers(buffer);
        source = buffer = 0;
    }
}
