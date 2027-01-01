package dev.enls.skilltree.client.ui;

import dev.enls.skilltree.client.SkillTreeClient;
import dev.enls.skilltree.core.Branch;
import dev.enls.skilltree.core.Skill;
import dev.enls.skilltree.core.SkillData;
import dev.enls.skilltree.core.SkillPoints;
import dev.enls.skilltree.core.Skills;
import dev.enls.skilltree.core.WorldSettings;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.LiteralText;
import net.minecraft.text.MutableText;
import net.minecraft.text.StringRenderable;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Formatting;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// one column per branch, keystones along the bottom. if the window is too short, crafting splits into two columns
@Environment(EnvType.CLIENT)
public class SkillTreeScreen extends Screen {
    private static final int FRAME = 18;
    private static final int TEXT_GAP = 4;
    private static final int LANE_STEP = 3;
    private static final int MARGIN = 4;
    private static final int PACK_GAP = 10;
    private static final int MIN_ROW = 20;
    private static final int MAX_ROW = 26;
    // hide names if there's less room than this
    private static final int MIN_TEXT = 30;

    private static final int LINE_OWNED = 0xFF3C8C3C;
    private static final int LINE_PARENT = 0xFF9A9A9A;
    private static final int LINE_DARK = 0xFF3A3A3A;
    private static final int KEYSTONE_RING = 0xFFAA55FF;

    private enum State { OWNED, FREE, BUYABLE, POOR, MISSING }

    private static final class Column {
        Branch branch;
        List<Skill> skills = new ArrayList<>();
        Map<Skill, Integer> laneOf = new HashMap<>();
        int lanes;
        boolean packed;
        Skill fan;
        int rows;
        int x, width, iconX, textWidth;
    }

    private static final class Node {
        Skill skill;
        Column column;
        int row;
        // -1 = single column, 0 = left, 1 = right
        int sub = -1;
        int x, y;
    }

    private final List<Column> columns = new ArrayList<>();
    private final Map<Skill, Node> nodes = new EnumMap<>(Skill.class);
    // waiting for the server to answer, so we don't buy twice
    private final EnumSet<Skill> pending = EnumSet.noneOf(Skill.class);
    private int titleY, statsY, headerY, keystoneRowY = -1, rowH;

    public SkillTreeScreen() {
        super(new TranslatableText("skilltree.screen.title"));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    void onSync() {
        pending.clear();
    }

    private ClientPlayerEntity player() {
        return client.player;
    }

    @Override
    public void tick() {
        if (client.player == null) onClose();
    }

    @Override
    protected void init() {
        columns.clear();
        nodes.clear();
        for (Branch b : Branch.values()) {
            Column c = new Column();
            c.branch = b;
            for (Skill s : Skill.values()) if (s.branch == b && !s.isKeystone()) c.skills.add(s);
            for (Skill s : Skill.values()) if (s.branch == b && s.isKeystone()) c.skills.add(s);
            columns.add(c);
        }
        layout();
    }

    private static boolean hasKeystone(Column c) {
        return !c.skills.isEmpty() && c.skills.get(c.skills.size() - 1).isKeystone();
    }

    private static int nonKeystoneCount(Column c) {
        return hasKeystone(c) ? c.skills.size() - 1 : c.skills.size();
    }

    private static List<Skill> branchPrereqs(Skill s) {
        List<Skill> out = new ArrayList<>();
        for (Skill p : s.prereqs()) if (p.branch == s.branch) out.add(p);
        return out;
    }

    private void layout() {
        boolean tall = height >= 300;
        titleY = tall ? 6 : 4;
        statsY = tall ? 18 : 14;
        headerY = tall ? 32 : 25;
        int nodesY = tall ? 44 : 36;
        int avail = height - nodesY - MARGIN;

        int singleRows = 0;
        for (Column c : columns) singleRows = Math.max(singleRows, nonKeystoneCount(c));
        boolean anyKeystone = false;
        for (Column c : columns) anyKeystone |= hasKeystone(c);
        int extraRow = anyKeystone ? 1 : 0;

        boolean anyPacked = false;
        Map<Skill, int[]> placement = new EnumMap<>(Skill.class);
        if ((singleRows + extraRow) * MIN_ROW > avail) {
            int fit = Math.max(1, avail / MIN_ROW - extraRow);
            for (Column c : columns) {
                if (nonKeystoneCount(c) > fit && pack(c, placement)) anyPacked = true;
            }
        }
        int maxRows = 0;
        for (Column c : columns) {
            if (!c.packed) {
                c.rows = nonKeystoneCount(c);
                assignLanes(c);
            }
            maxRows = Math.max(maxRows, c.rows);
        }
        int totalRows = maxRows + extraRow;
        rowH = MathHelper.clamp(avail / Math.max(1, totalRows), FRAME + 1, MAX_ROW);

        layoutColumns(!anyPacked);

        keystoneRowY = anyKeystone ? nodesY + maxRows * rowH : -1;
        for (Column c : columns) {
            int center = c.x + c.width / 2;
            for (int i = 0; i < c.skills.size(); i++) {
                Skill s = c.skills.get(i);
                Node n = new Node();
                n.skill = s;
                n.column = c;
                if (s.isKeystone()) {
                    n.row = maxRows;
                    n.x = c.packed ? center - FRAME / 2 : c.iconX;
                } else if (c.packed) {
                    int[] p = placement.get(s);
                    n.row = p[0];
                    n.sub = p[1];
                    n.x = n.sub < 0 ? center - FRAME / 2
                            : n.sub == 0 ? center - PACK_GAP / 2 - FRAME : center + PACK_GAP / 2;
                } else {
                    n.row = i;
                    n.x = c.iconX;
                }
                n.y = nodesY + n.row * rowH;
                nodes.put(s, n);
            }
        }
    }

    // split into two columns under the skill most others depend on (workbench). false if the branch doesn't fit that
    private static boolean pack(Column c, Map<Skill, int[]> placement) {
        int n = nonKeystoneCount(c);
        List<Skill> list = c.skills.subList(0, n);
        Map<Skill, List<Skill>> children = new HashMap<>();
        for (Skill s : list) {
            List<Skill> pr = branchPrereqs(s);
            if (pr.size() > 1) return false;
            if (pr.size() == 1) {
                List<Skill> ch = children.get(pr.get(0));
                if (ch == null) children.put(pr.get(0), ch = new ArrayList<>());
                ch.add(s);
            }
        }
        Skill fan = null;
        int best = 2;
        for (Skill s : list) {
            List<Skill> ch = children.get(s);
            if (ch != null && ch.size() > best) {
                best = ch.size();
                fan = s;
            }
        }
        if (fan == null) return false;

        EnumSet<Skill> grid = EnumSet.noneOf(Skill.class);
        collect(fan, children, grid);
        int fanIndex = list.indexOf(fan);
        Map<Skill, int[]> local = new EnumMap<>(Skill.class);
        int row = 0;
        for (int i = 0; i <= fanIndex; i++) {
            Skill s = list.get(i);
            if (!grid.contains(s)) local.put(s, new int[]{row++, -1});
        }
        int gridStart = row;
        Map<Integer, boolean[]> used = new HashMap<>();
        for (Skill s : children.get(fan)) {
            if (local.containsKey(s)) continue;
            int r = gridStart;
            int sub;
            while (true) {
                boolean[] u = used.get(r);
                if (u == null || !u[0]) { sub = 0; break; }
                if (!u[1]) { sub = 1; break; }
                r++;
            }
            place(s, r, sub, children, used, local);
        }
        int end = gridStart;
        for (int[] p : local.values()) end = Math.max(end, p[0] + 1);
        for (int i = fanIndex + 1; i < n; i++) {
            Skill s = list.get(i);
            if (!grid.contains(s) && !local.containsKey(s)) local.put(s, new int[]{end++, -1});
        }
        if (end >= n) return false;
        placement.putAll(local);
        c.packed = true;
        c.fan = fan;
        c.rows = end;
        c.lanes = 0;
        c.laneOf.clear();
        return true;
    }

    private static void collect(Skill s, Map<Skill, List<Skill>> children, EnumSet<Skill> out) {
        List<Skill> ch = children.get(s);
        if (ch == null) return;
        for (Skill c : ch) if (out.add(c)) collect(c, children, out);
    }

    private static void place(Skill s, int row, int sub, Map<Skill, List<Skill>> children,
                              Map<Integer, boolean[]> used, Map<Skill, int[]> out) {
        boolean[] u = used.get(row);
        if (u == null) used.put(row, u = new boolean[2]);
        u[sub] = true;
        out.put(s, new int[]{row, sub});
        List<Skill> ch = children.get(s);
        if (ch == null) return;
        int r = row + 1;
        for (Skill c : ch) {
            if (out.containsKey(c)) continue;
            while (used.get(r) != null && used.get(r)[sub]) r++;
            place(c, r, sub, children, used, out);
            r++;
        }
    }

    // lines for children that aren't right below their parent, placed so they don't cross
    private static void assignLanes(Column c) {
        c.laneOf.clear();
        List<Skill> laneParents = new ArrayList<>();
        for (int i = 0; i < c.skills.size(); i++) {
            Skill child = c.skills.get(i);
            for (Skill p : branchPrereqs(child)) {
                int pi = c.skills.indexOf(p);
                if (pi >= 0 && i != pi + 1 && !laneParents.contains(p)) laneParents.add(p);
            }
        }
        laneParents.sort((a, b) -> Integer.compare(depth(b), depth(a)));
        for (int i = 0; i < laneParents.size(); i++) c.laneOf.put(laneParents.get(i), i);
        c.lanes = laneParents.size();
    }

    private static int depth(Skill s) {
        int d = 0;
        for (Skill p : branchPrereqs(s)) d = Math.max(d, depth(p) + 1);
        return d;
    }

    private static int gutter(Column c) {
        return c.lanes == 0 ? 0 : c.lanes * LANE_STEP + 2;
    }

    private static int nodeBlock(Column c) {
        return c.packed ? 2 * FRAME + PACK_GAP : gutter(c) + FRAME;
    }

    private void layoutColumns(boolean allowNames) {
        int avail = width - 2 * MARGIN;
        int count = columns.size();
        int[] base = new int[count];
        int[] want = new int[count];
        int baseSum = 0, wantSum = 0;
        for (int i = 0; i < count; i++) {
            Column c = columns.get(i);
            base[i] = nodeBlock(c) + TEXT_GAP + 4;
            int w = 0;
            for (Skill s : c.skills) {
                int lw = textRenderer.getWidth(I18n.translate(s.translationKey()));
                if (s.maxLevel > 1) lw += textRenderer.getWidth(" 0/0");
                w = Math.max(w, lw);
            }
            want[i] = w;
            baseSum += base[i];
            wantSum += w;
        }
        int textAvail = avail - baseSum;
        boolean names = allowNames;
        int[] text = new int[count];
        if (names) {
            for (int i = 0; i < count; i++) {
                text[i] = textAvail >= wantSum ? want[i] : wantSum == 0 ? 0 : want[i] * Math.max(0, textAvail) / wantSum;
                if (text[i] < Math.min(MIN_TEXT, want[i])) names = false;
            }
        }
        int x = MARGIN;
        if (!names) {
            for (int i = 0; i < count; i++) {
                Column c = columns.get(i);
                c.x = MARGIN + avail * i / count;
                c.width = MARGIN + avail * (i + 1) / count - c.x;
                c.textWidth = 0;
                c.iconX = c.x + (c.width - nodeBlock(c)) / 2 + gutter(c);
            }
            return;
        }
        int extra = textAvail >= wantSum ? (textAvail - wantSum) / count : 0;
        for (int i = 0; i < count; i++) {
            Column c = columns.get(i);
            c.textWidth = text[i];
            c.width = base[i] + text[i] + extra;
            c.x = x;
            int block = nodeBlock(c) + TEXT_GAP + c.textWidth;
            c.iconX = c.x + Math.max(0, (c.width - block) / 2) + gutter(c);
            x += c.width;
        }
    }

    private State state(Skill s) {
        switch (SkillPoints.check(player(), s)) {
            case FREE: return State.FREE;
            case MAXED: return State.OWNED;
            case OK: return State.BUYABLE;
            case NOT_ENOUGH_POINTS: return State.POOR;
            default: return State.MISSING;
        }
    }

    private static int textColor(State st) {
        switch (st) {
            case OWNED: return 0xFF55FF55;
            case FREE: return 0xFF6A9A6A;
            case BUYABLE: return 0xFFFFAA00;
            case POOR: return 0xFFAAAAAA;
            default: return 0xFF555555;
        }
    }

    private static Formatting formatting(State st) {
        switch (st) {
            case OWNED: return Formatting.GREEN;
            case FREE: return Formatting.DARK_GREEN;
            case BUYABLE: return Formatting.GOLD;
            case POOR: return Formatting.GRAY;
            default: return Formatting.DARK_GRAY;
        }
    }

    private boolean owned(Skill s) {
        return Skills.has(player(), s);
    }

    private int lineColor(Skill parent, Skill child) {
        return owned(child) ? LINE_OWNED : owned(parent) ? LINE_PARENT : LINE_DARK;
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        renderBackground(matrices);
        if (player() == null) return;
        SkillData data = Skills.CLIENT;

        drawCenteredText(matrices, textRenderer, title, width / 2, titleY, 0xFFFFFF);
        renderStats(matrices, data);

        for (Column c : columns) {
            StringRenderable name = textRenderer.trimToWidth(new TranslatableText(c.branch.translationKey()), c.width - 2);
            int nw = textRenderer.getWidth(name);
            textRenderer.drawWithShadow(matrices, name, c.x + (c.width - nw) / 2.0F, headerY, 0xFFFFFF55);
        }
        if (keystoneRowY >= 0 && rowH - FRAME >= 4) {
            int sy = keystoneRowY - 3;
            fill(matrices, MARGIN + 8, sy, width - MARGIN - 8, sy + 1, 0x40AA55FF);
        }

        renderLines(matrices);

        float pulse = (MathHelper.sin(Util.getMeasuringTimeMs() / 250.0F) + 1.0F) / 2.0F;
        Node hovered = null;
        for (Node n : nodes.values()) {
            State st = state(n.skill);
            renderNode(matrices, n, st, pulse);
            if (isOver(n, mouseX, mouseY)) hovered = n;
        }

        super.render(matrices, mouseX, mouseY, delta);

        if (hovered != null) {
            renderTooltip(matrices, tooltip(hovered.skill), mouseX, mouseY);
        }
    }

    private void renderStats(MatrixStack matrices, SkillData data) {
        Text points = new TranslatableText("skilltree.screen.points", data.points());
        Text earned = new TranslatableText("skilltree.screen.earned", data.earned());
        Text diff = new TranslatableText("skilltree.screen.difficulty",
                new TranslatableText(WorldSettings.client().difficulty.translationKey()));
        int pw = textRenderer.getWidth(points), ew = textRenderer.getWidth(earned), dw = textRenderer.getWidth(diff);
        int gap = 14;
        int x = width / 2 - (pw + ew + dw + 2 * gap) / 2;
        textRenderer.drawWithShadow(matrices, points, x, statsY, data.points() > 0 ? 0xFFFFAA00 : 0xFFAAAAAA);
        x += pw + gap;
        textRenderer.drawWithShadow(matrices, earned, x, statsY, 0xFFAAAAAA);
        x += ew + gap;
        textRenderer.drawWithShadow(matrices, diff, x, statsY, 0xFF55FFFF);
    }

    private void renderLines(MatrixStack matrices) {
        for (Column c : columns) {
            if (c.packed) renderTrunk(matrices, c);
        }
        for (Node n : nodes.values()) {
            for (Skill p : branchPrereqs(n.skill)) {
                Node pn = nodes.get(p);
                if (pn == null || pn.column != n.column) continue;
                int color = lineColor(p, n.skill);
                Column c = n.column;
                if (c.packed && p == c.fan) {
                    int cx = c.x + c.width / 2, cy = n.y + FRAME / 2;
                    if (n.sub < 0) vLine(matrices, cx, pn.y + FRAME, n.y, color);
                    else hLine(matrices, cx, n.sub == 0 ? n.x + FRAME : n.x, cy, color);
                } else if (pn.x == n.x) {
                    vLine(matrices, pn.x + FRAME / 2, pn.y + FRAME, n.y, color);
                } else if (!c.packed) {
                    Integer lane = c.laneOf.get(p);
                    int lx = c.iconX - 3 - LANE_STEP * (lane == null ? 0 : lane);
                    int py = pn.y + FRAME / 2, cy = n.y + FRAME / 2;
                    hLine(matrices, lx, pn.x, py, color);
                    vLine(matrices, lx, py, cy + 1, color);
                    hLine(matrices, lx, n.x, cy, color);
                } else {
                    int px = pn.x + FRAME / 2, cy = n.y + FRAME / 2;
                    vLine(matrices, px, pn.y + FRAME, cy + 1, color);
                    hLine(matrices, px, n.x < pn.x ? n.x + FRAME : n.x, cy, color);
                }
            }
        }
    }

    private void renderTrunk(MatrixStack matrices, Column c) {
        Node fan = nodes.get(c.fan);
        if (fan == null) return;
        int bottom = -1;
        for (Node n : nodes.values()) {
            if (n.column == c && n.sub >= 0 && branchPrereqs(n.skill).contains(c.fan)) bottom = Math.max(bottom, n.y + FRAME / 2 + 1);
        }
        if (bottom < 0) return;
        vLine(matrices, c.x + c.width / 2, fan.y + FRAME, bottom, owned(c.fan) ? LINE_PARENT : LINE_DARK);
    }

    private void renderNode(MatrixStack matrices, Node n, State st, float pulse) {
        int border, bg;
        switch (st) {
            case OWNED: border = 0xFF55FF55; bg = 0xFF1E3A1E; break;
            case FREE: border = 0xFF4A6A4A; bg = 0xFF18241A; break;
            case BUYABLE: border = lerpColor(0xFFFFAA00, 0xFFFFFF77, pulse); bg = 0xFF3A2E10; break;
            case POOR: border = 0xFFAAAAAA; bg = 0xFF2A2A2A; break;
            default: border = 0xFF444444; bg = 0xFF151515; break;
        }
        if (n.skill.isKeystone()) {
            fill(matrices, n.x - 2, n.y - 2, n.x + FRAME + 2, n.y + FRAME + 2, KEYSTONE_RING);
            fill(matrices, n.x - 1, n.y - 1, n.x + FRAME + 1, n.y + FRAME + 1, 0xFF000000);
        }
        fill(matrices, n.x, n.y, n.x + FRAME, n.y + FRAME, border);
        fill(matrices, n.x + 1, n.y + 1, n.x + FRAME - 1, n.y + FRAME - 1, bg);
        itemRenderer.renderInGui(new ItemStack(n.skill.icon()), n.x + 1, n.y + 1);
        int dim = st == State.MISSING ? 0xB0000000 : st == State.POOR ? 0x60000000 : st == State.FREE ? 0x70000000 : 0;

        // draw above the item
        matrices.push();
        matrices.translate(0, 0, 300);
        if (dim != 0) fill(matrices, n.x + 1, n.y + 1, n.x + FRAME - 1, n.y + FRAME - 1, dim);
        String level = levelText(n.skill);
        if (level != null && n.column.textWidth == 0) {
            int lw = textRenderer.getWidth(level);
            textRenderer.drawWithShadow(matrices, level, n.x + FRAME + 1 - lw, n.y + FRAME - 7, levelColor(n.skill));
        }
        matrices.pop();

        if (n.column.textWidth > 0) {
            String label = I18n.translate(n.skill.translationKey());
            float ty = n.y + (FRAME - 8) / 2.0F;
            int tx = n.x + FRAME + TEXT_GAP;
            if (level != null) {
                String lv = " " + level;
                label = trim(label, n.column.textWidth - textRenderer.getWidth(lv));
                int end = textRenderer.drawWithShadow(matrices, label, tx, ty, textColor(st));
                textRenderer.drawWithShadow(matrices, lv, end - 1, ty, levelColor(n.skill));
            } else {
                textRenderer.drawWithShadow(matrices, trim(label, n.column.textWidth), tx, ty, textColor(st));
            }
        }
    }

    private String levelText(Skill s) {
        if (s.maxLevel <= 1) return null;
        return Skills.level(player(), s) + "/" + s.maxLevel;
    }

    private int levelColor(Skill s) {
        int lv = Skills.level(player(), s);
        return lv >= s.maxLevel ? 0xFF55FF55 : lv > 0 ? 0xFFFFFF55 : 0xFFFFFFFF;
    }

    private String trim(String s, int maxWidth) {
        if (textRenderer.getWidth(s) <= maxWidth) return s;
        return textRenderer.trimToWidth(s, Math.max(0, maxWidth - textRenderer.getWidth("..."))) + "...";
    }

    private List<StringRenderable> tooltip(Skill s) {
        State st = state(s);
        ClientPlayerEntity player = player();
        List<StringRenderable> lines = new ArrayList<>();
        lines.add(new TranslatableText(s.translationKey()).formatted(formatting(st), Formatting.BOLD));
        int wrap = Math.max(120, Math.min(200, width / 2));
        lines.addAll(textRenderer.wrapLines(new TranslatableText(s.descriptionKey()).formatted(Formatting.GRAY), wrap));
        if (s.isKeystone()) {
            lines.add(new TranslatableText("skilltree.screen.keystone").formatted(Formatting.LIGHT_PURPLE));
        }
        if (s.maxLevel > 1) {
            lines.add(new TranslatableText("skilltree.screen.level", Skills.level(player, s), s.maxLevel).formatted(Formatting.YELLOW));
        }
        if (st == State.FREE) {
            lines.add(new TranslatableText("skilltree.screen.free").formatted(Formatting.DARK_GREEN));
            return lines;
        }
        if (st != State.OWNED) {
            lines.add(new TranslatableText("skilltree.screen.cost", Skills.cost(player, s)).formatted(Formatting.AQUA));
        }

        Skill[] prereqs = s.prereqs();
        boolean missingPrereq = false;
        for (Skill p : prereqs) missingPrereq |= !owned(p);
        if (prereqs.length > 0) {
            lines.add(new TranslatableText("skilltree.screen.requires", joinPrereqs(prereqs))
                    .formatted(missingPrereq ? Formatting.RED : Formatting.GRAY));
        }
        if (s.isKeystone()) {
            int have = SkillPoints.branchSkillsOwned(player, s.branch);
            int need = Skill.KEYSTONE_BRANCH_SKILLS;
            lines.add(new TranslatableText("skilltree.screen.keystone_requires", need,
                    new TranslatableText(s.branch.translationKey()), Math.min(have, need), need)
                    .formatted(have >= need ? Formatting.GREEN : Formatting.RED));
        }
        switch (st) {
            case OWNED: lines.add(new TranslatableText("skilltree.screen.owned").formatted(Formatting.GREEN)); break;
            case BUYABLE: lines.add(new TranslatableText("skilltree.screen.click_to_buy").formatted(Formatting.GOLD)); break;
            case POOR: lines.add(new TranslatableText("skilltree.screen.not_enough").formatted(Formatting.RED)); break;
            default: break;
        }
        return lines;
    }

    private Text joinPrereqs(Skill[] prereqs) {
        MutableText out = new LiteralText("");
        for (int i = 0; i < prereqs.length; i++) {
            if (i > 0) out.append(new LiteralText(", ").formatted(Formatting.GRAY));
            out.append(new TranslatableText(prereqs[i].translationKey()).formatted(owned(prereqs[i]) ? Formatting.GREEN : Formatting.RED));
        }
        return out;
    }

    private boolean isOver(Node n, double mx, double my) {
        int right = n.x + FRAME + (n.column.textWidth > 0 && !n.column.packed ? TEXT_GAP + n.column.textWidth : 0);
        return mx >= n.x && mx < right && my >= n.y && my < n.y + FRAME;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && player() != null) {
            for (Node n : nodes.values()) {
                if (!isOver(n, mouseX, mouseY)) continue;
                if (SkillPoints.check(player(), n.skill) == SkillPoints.UnlockResult.OK && pending.add(n.skill)) {
                    SkillTreeClient.requestUnlock(n.skill);
                    client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0F));
                }
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (SkillTreeUi.openKey != null && SkillTreeUi.openKey.matchesKey(keyCode, scanCode)) {
            onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private static void hLine(MatrixStack m, int x1, int x2, int y, int color) {
        fill(m, Math.min(x1, x2), y, Math.max(x1, x2), y + 1, color);
    }

    private static void vLine(MatrixStack m, int x, int y1, int y2, int color) {
        fill(m, x, Math.min(y1, y2), x + 1, Math.max(y1, y2), color);
    }

    private static int lerpColor(int a, int b, float t) {
        int r = 0xFF000000;
        for (int shift = 0; shift <= 16; shift += 8) {
            int ca = (a >> shift) & 0xFF, cb = (b >> shift) & 0xFF;
            r |= ((int) (ca + (cb - ca) * t) & 0xFF) << shift;
        }
        return r;
    }
}
