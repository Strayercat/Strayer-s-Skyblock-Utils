package com.skyblockutils.utils;

import com.mojang.brigadier.LiteralMessage;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public final class RelativeBlockPosArgument implements ArgumentType<RelativeBlockPosArgument.Pos> {
    private static final Collection<String> EXAMPLES = List.of("0 64 0", "~ ~ ~", "~1 ~ ~-2");
    private static final SimpleCommandExceptionType INCOMPLETE = new SimpleCommandExceptionType(new LiteralMessage("Expected x y z"));

    public record Coord(boolean relative, int value) {
        int resolve(int origin) {
            return relative ? origin + value : value;
        }
    }

    public record Pos(Coord x, Coord y, Coord z) {
        public BlockPos resolve(BlockPos origin) {
            return new BlockPos(x.resolve(origin.getX()), y.resolve(origin.getY()), z.resolve(origin.getZ()));
        }
    }

    private RelativeBlockPosArgument() {
    }

    public static RelativeBlockPosArgument blockPos() {
        return new RelativeBlockPosArgument();
    }

    public static Pos get(CommandContext<?> context, String name) {
        return context.getArgument(name, Pos.class);
    }

    @Override
    public Pos parse(StringReader reader) throws CommandSyntaxException {
        int start = reader.getCursor();
        Coord x = coord(reader);
        separator(reader, start);
        Coord y = coord(reader);
        separator(reader, start);
        Coord z = coord(reader);
        return new Pos(x, y, z);
    }

    private static void separator(StringReader reader, int start) throws CommandSyntaxException {
        if (!reader.canRead() || reader.peek() != ' ') {
            reader.setCursor(start);
            throw INCOMPLETE.createWithContext(reader);
        }
        reader.skip();
    }

    private static Coord coord(StringReader reader) throws CommandSyntaxException {
        if (reader.canRead() && reader.peek() == '~') {
            reader.skip();
            if (reader.canRead() && reader.peek() != ' ') return new Coord(true, reader.readInt());
            return new Coord(true, 0);
        }
        return new Coord(false, reader.readInt());
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        String remaining = builder.getRemaining();
        List<String> options = new ArrayList<>();
        options.add("~ ~ ~");
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            BlockPos pos = player.blockPosition();
            options.add(pos.getX() + " " + pos.getY() + " " + pos.getZ());
        }
        for (String option : options) {
            if (option.startsWith(remaining)) builder.suggest(option);
        }
        return builder.buildFuture();
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}