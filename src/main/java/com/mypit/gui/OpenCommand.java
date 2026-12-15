package com.mypit.gui;

import com.mypit.MyPit;
import com.mypit.Settings;
import com.mypit.core.PlayerLists;
import com.mypit.core.PlayerLists.Kind;
import com.mypit.core.TradeItem;
import com.mypit.feature.FocusMode;
import com.mypit.feature.LobbyWatcher;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** /mypit 뒤에 friend, enemy, focus, list, trade를 붙여 쓴다. */
public class OpenCommand extends CommandBase {
    private static final List<String> WORDS = Arrays.asList("friend", "enemy", "focus", "list", "trade");
    private static final String TRADE_HELP = "\u00A7e사용법: /mypit trade 7 vile  (vile, pants, cactus, feather, gem)  |  /mypit trade off";

    @Override
    public String getCommandName() {
        return "mypit";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/mypit";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        if (args.length == 0) {
            MyPit.openSettings = true;
            return;
        }
        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "friend":
                toggle(sender, args, Kind.FRIEND, "친구");
                break;
            case "enemy":
                toggle(sender, args, Kind.ENEMY, "적");
                break;
            case "focus":
                focus(sender, args);
                break;
            case "list":
                reply(sender, "\u00A7a친구: \u00A7f" + joined(Kind.FRIEND));
                reply(sender, "\u00A7c적: \u00A7f" + joined(Kind.ENEMY));
                break;
            case "trade":
                trade(sender, args);
                break;
            default:
                reply(sender, "\u00A7e쓸 수 있는 말: " + String.join(", ", WORDS));
        }
    }

    private static void toggle(ICommandSender sender, String[] args, Kind kind, String korean) {
        if (args.length != 2 || !PlayerLists.isValidName(args[1])) {
            reply(sender, "\u00A7e사용법: /mypit " + args[0] + " 이름  (한 번 더 쓰면 빠집니다)");
            return;
        }
        boolean added = Settings.LISTS.toggle(kind, args[1]);
        Settings.save();
        LobbyWatcher.refreshNameTags();
        reply(sender, "\u00A7f" + args[1] + " 님을 " + korean + " 목록" + (added ? "에 \u00A7a넣었습니다." : "에서 \u00A7c뺐습니다."));
    }

    private static void focus(ICommandSender sender, String[] args) {
        if (args.length == 2 && args[1].equalsIgnoreCase("off")) {
            FocusMode.target = "";
            reply(sender, "\u00A7a이제 모두 보입니다.");
        } else if (args.length == 2 && PlayerLists.isValidName(args[1])) {
            FocusMode.target = args[1];
            reply(sender, "\u00A7b" + args[1] + " 님과 친구만 보입니다. \u00A7e안 보이는 사람도 나를 때릴 수 있습니다. \u00A77끄기: /mypit focus off");
        } else {
            reply(sender, "\u00A7e사용법: /mypit focus 이름  |  /mypit focus off");
        }
    }

    private static void trade(ICommandSender sender, String[] args) {
        if (args.length == 2 && args[1].equalsIgnoreCase("off")) {
            Settings.tradeAmount = 0;
            Settings.save();
            reply(sender, "\u00A7a거래 목표를 지웠습니다.");
            return;
        }
        TradeItem item = args.length == 3 ? TradeItem.fromKey(args[2]) : null;
        int amount = args.length == 3 ? parseAmount(args[1]) : 0;
        if (item == null || amount <= 0) {
            reply(sender, TRADE_HELP);
            return;
        }
        Settings.tradeItem = item;
        Settings.tradeAmount = amount;
        Settings.save();
        reply(sender, "\u00A7a거래 목표: " + item.korean + " " + amount + "개");
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender sender, String[] args, BlockPos pos) {
        if (args.length == 1) return startingWith(WORDS, args[0]);
        boolean wantsName = args.length == 2 && Arrays.asList("friend", "enemy", "focus").contains(args[0].toLowerCase(Locale.ROOT));
        return wantsName ? startingWith(LobbyWatcher.players(), args[1]) : new ArrayList<>();
    }

    private static List<String> startingWith(List<String> options, String typed) {
        List<String> result = new ArrayList<>();
        for (String option : options) {
            if (option.toLowerCase(Locale.ROOT).startsWith(typed.toLowerCase(Locale.ROOT))) result.add(option);
        }
        return result;
    }

    private static String joined(Kind kind) {
        List<String> names = Settings.LISTS.names(kind);
        return names.isEmpty() ? "없음" : String.join(", ", names);
    }

    private static int parseAmount(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static void reply(ICommandSender sender, String text) {
        sender.addChatMessage(new ChatComponentText("\u00A76[MyPit] " + text));
    }
}
