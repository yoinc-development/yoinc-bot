package ch.yoinc.tasks;

import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.entities.channel.concrete.ThreadChannel;
import net.dv8tion.jda.api.managers.channel.concrete.ThreadChannelManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Properties;
import java.util.function.Consumer;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class DestinyTaskTest {

    private DestinyTask task;

    @BeforeEach
    void setUp() {
        task = new DestinyTask();
    }

    @Test
    void sendPowerEmbed_postsIntoConfiguredThread() {
        JDA jda = mock(JDA.class);
        ThreadChannel thread = mock(ThreadChannel.class, RETURNS_DEEP_STUBS);
        MessageEmbed embed = mock(MessageEmbed.class);
        when(jda.getThreadChannelById("123")).thenReturn(thread);
        when(thread.isArchived()).thenReturn(false);

        task.sendPowerEmbed(jda, props("123"), embed);

        verify(thread).sendMessageEmbeds(embed);
        verify(jda, never()).getTextChannelById(anyString());
    }

    @Test
    void sendPowerEmbed_trimsThreadID() {
        JDA jda = mock(JDA.class);
        ThreadChannel thread = mock(ThreadChannel.class, RETURNS_DEEP_STUBS);
        MessageEmbed embed = mock(MessageEmbed.class);
        when(jda.getThreadChannelById("123")).thenReturn(thread);
        when(thread.isArchived()).thenReturn(false);

        task.sendPowerEmbed(jda, props(" 123 "), embed);

        verify(thread).sendMessageEmbeds(embed);
    }

    @Test
    void sendPowerEmbed_unarchivesThreadBeforePosting() {
        JDA jda = mock(JDA.class);
        ThreadChannel thread = mock(ThreadChannel.class, RETURNS_DEEP_STUBS);
        MessageEmbed embed = mock(MessageEmbed.class);
        when(jda.getThreadChannelById("123")).thenReturn(thread);
        when(thread.isArchived()).thenReturn(true);
        ThreadChannelManager manager = mock(ThreadChannelManager.class);
        when(thread.getManager()).thenReturn(manager);
        when(manager.setArchived(false)).thenReturn(manager);
        doAnswer(inv -> {
            Consumer<Object> success = inv.getArgument(0);
            success.accept(null);
            return null;
        }).when(manager).queue(any(), any());

        task.sendPowerEmbed(jda, props("123"), embed);

        verify(manager).setArchived(false);
        verify(thread).sendMessageEmbeds(embed);
    }

    @Test
    void sendPowerEmbed_doesNotPostWhenUnarchiveFails() {
        JDA jda = mock(JDA.class);
        ThreadChannel thread = mock(ThreadChannel.class, RETURNS_DEEP_STUBS);
        MessageEmbed embed = mock(MessageEmbed.class);
        when(jda.getThreadChannelById("123")).thenReturn(thread);
        when(thread.isArchived()).thenReturn(true);
        ThreadChannelManager manager = mock(ThreadChannelManager.class);
        when(thread.getManager()).thenReturn(manager);
        when(manager.setArchived(false)).thenReturn(manager);
        doAnswer(inv -> {
            Consumer<Throwable> failure = inv.getArgument(1);
            failure.accept(new RuntimeException("missing permission"));
            return null;
        }).when(manager).queue(any(), any());

        task.sendPowerEmbed(jda, props("123"), embed);

        verify(thread, never()).sendMessageEmbeds(embed);
    }

    @Test
    void sendPowerEmbed_skipsWhenThreadNotFound() {
        JDA jda = mock(JDA.class);
        MessageEmbed embed = mock(MessageEmbed.class);
        when(jda.getThreadChannelById("123")).thenReturn(null);

        task.sendPowerEmbed(jda, props("123"), embed);

        verify(jda).getThreadChannelById("123");
        verifyNoMoreInteractions(jda);
    }

    @Test
    void sendPowerEmbed_skipsWhenThreadUnset() {
        for (String value : new String[]{null, "", "  ", "0"}) {
            JDA jda = mock(JDA.class);
            MessageEmbed embed = mock(MessageEmbed.class);

            task.sendPowerEmbed(jda, props(value), embed);

            verifyNoMoreInteractions(jda);
        }
    }

    private static Properties props(String threadID) {
        Properties properties = new Properties();
        if (threadID != null) {
            properties.setProperty("discord.thread.destiny", threadID);
        }
        return properties;
    }
}
