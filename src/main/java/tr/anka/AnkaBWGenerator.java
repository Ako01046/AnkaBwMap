package tr.anka;

import org.bukkit.*;
import org.bukkit.block.*;
import org.bukkit.block.data.Bisected;
import org.bukkit.block.data.type.Bed;
import org.bukkit.block.data.type.Stairs;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;
import java.lang.reflect.Array;
import java.util.*;

public class AnkaBWGenerator extends JavaPlugin implements CommandExecutor, TabCompleter {

    record TakimBilgi(String ad, Material yun, Material kil, Material yatak, Material bayrak) {}
    record TemaPalet(Material ana, Material sus, Material ahsap, Material kutuk, Material merdiven, Material cit, Material cam) {}

    private final List<TakimBilgi> tumTakimlar = List.of(
        new TakimBilgi("kirmizi", Material.RED_WOOL, Material.RED_TERRACOTTA, Material.RED_BED, Material.RED_BANNER),
        new TakimBilgi("mavi", Material.BLUE_WOOL, Material.BLUE_TERRACOTTA, Material.BLUE_BED, Material.BLUE_BANNER),
        new TakimBilgi("yesil", Material.GREEN_WOOL, Material.GREEN_TERRACOTTA, Material.GREEN_BED, Material.GREEN_BANNER),
        new TakimBilgi("sari", Material.YELLOW_WOOL, Material.YELLOW_TERRACOTTA, Material.YELLOW_BED, Material.YELLOW_BANNER),
        new TakimBilgi("turkuaz", Material.CYAN_WOOL, Material.CYAN_TERRACOTTA, Material.CYAN_BED, Material.CYAN_BANNER),
        new TakimBilgi("beyaz", Material.WHITE_WOOL, Material.WHITE_TERRACOTTA, Material.WHITE_BED, Material.WHITE_BANNER),
        new TakimBilgi("pembe", Material.PINK_WOOL, Material.PINK_TERRACOTTA, Material.PINK_BED, Material.PINK_BANNER),
        new TakimBilgi("gri", Material.GRAY_WOOL, Material.GRAY_TERRACOTTA, Material.GRAY_BED, Material.GRAY_BANNER),
        new TakimBilgi("turuncu", Material.ORANGE_WOOL, Material.ORANGE_TERRACOTTA, Material.ORANGE_BED, Material.ORANGE_BANNER),
        new TakimBilgi("mor", Material.PURPLE_WOOL, Material.PURPLE_TERRACOTTA, Material.PURPLE_BED, Material.PURPLE_BANNER),
        new TakimBilgi("siyah", Material.BLACK_WOOL, Material.BLACK_TERRACOTTA, Material.BLACK_BED, Material.BLACK_BANNER),
        new TakimBilgi("acikmavi", Material.LIGHT_BLUE_WOOL, Material.LIGHT_BLUE_TERRACOTTA, Material.LIGHT_BLUE_BED, Material.LIGHT_BLUE_BANNER)
    );

    @Override
    public void onEnable() {
        PluginCommand cmd = getCommand("bwolustur");
        if (cmd != null) { cmd.setExecutor(this); cmd.setTabCompleter(this); }
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String... args) {
        List<String> a = Arrays.asList(args);
        List<String> liste = new ArrayList<>();
        if (!sender.isOp()) return liste;
        if (a.size() == 1) liste.addAll(List.of("solo1", "solo2", "duo1", "trio1", "4v4_1", "duello1"));
        else if (a.size() == 2) liste.addAll(List.of("solo", "duo", "trio", "4v4", "mega", "duello"));
        else if (a.size() == 3) liste.addAll(List.of("hypixel", "col", "buz", "nether", "orman", "end", "japon", "okyanus", "altin", "volkan"));
        String son = a.get(a.size() - 1).toLowerCase();
        return liste.stream().filter(s -> s.startsWith(son)).toList();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String... args) {
        if (!(sender instanceof Player p)) return true;
        String prf = "§8[§6AnkaBWGen v10§8] ";
        if (!p.isOp()) { p.sendMessage(prf + "§cYetkin yok!"); return true; }

        List<String> a = Arrays.asList(args);
        if (a.isEmpty()) {
            p.sendMessage(prf + "§e/bwolustur <arena> [solo|duo|trio|4v4|mega|duello] [tema]");
            p.sendMessage(prf + "§7Temalar: hypixel, col, buz, nether, orman, end, japon, okyanus, altin, volkan");
            return true;
        }

        String arenaAdi = a.get(0).toLowerCase();
        String mod = a.size() >= 2 ? a.get(1).toLowerCase() : "solo";
        int takimSayisi = switch (mod) {
            case "solo", "mega" -> 12;
            case "duo" -> 8;
            case "duello" -> 2;
            default -> 4;
        };
        String tema = a.size() >= 3 ? a.get(2).toLowerCase() : "hypixel";
        Location merkez = p.getLocation().getBlock().getLocation();
        merkez.setY(80);

        p.sendMessage(prf + "§e" + arenaAdi + " §a(" + mod.toUpperCase() + " - " + takimSayisi + " Ada, Tema: " + tema + ") insa ediliyor...");
        haritayiInsaEt(p, merkez, arenaAdi, takimSayisi, tema);
        p.sendMessage(prf + "§a§lHARITA HAZIR! §e/bw katil " + arenaAdi + " §ayazarak oynayabilirsin!");
        return true;
    }

    private TemaPalet temaSec(String tema) {
        return switch (tema) {
            case "col" -> new TemaPalet(Material.SMOOTH_SANDSTONE, Material.CHISELED_SANDSTONE, Material.ACACIA_PLANKS, Material.STRIPPED_ACACIA_LOG, Material.SANDSTONE_STAIRS, Material.ACACIA_FENCE, Material.ORANGE_STAINED_GLASS);
            case "buz" -> new TemaPalet(Material.PACKED_ICE, Material.BLUE_ICE, Material.SPRUCE_PLANKS, Material.SPRUCE_LOG, Material.SPRUCE_STAIRS, Material.SPRUCE_FENCE, Material.LIGHT_BLUE_STAINED_GLASS);
            case "nether" -> new TemaPalet(Material.NETHER_BRICKS, Material.CHISELED_NETHER_BRICKS, Material.CRIMSON_PLANKS, Material.CRIMSON_STEM, Material.NETHER_BRICK_STAIRS, Material.NETHER_BRICK_FENCE, Material.RED_STAINED_GLASS);
            case "orman" -> new TemaPalet(Material.MOSSY_STONE_BRICKS, Material.MOSS_BLOCK, Material.JUNGLE_PLANKS, Material.JUNGLE_LOG, Material.MOSSY_STONE_BRICK_STAIRS, Material.JUNGLE_FENCE, Material.GREEN_STAINED_GLASS);
            case "end" -> new TemaPalet(Material.END_STONE_BRICKS, Material.PURPUR_PILLAR, Material.PURPUR_BLOCK, Material.OBSIDIAN, Material.PURPUR_STAIRS, Material.END_ROD, Material.PURPLE_STAINED_GLASS);
            case "japon" -> new TemaPalet(Material.DARK_PRISMARINE, Material.POLISHED_BLACKSTONE_BRICKS, Material.CHERRY_PLANKS, Material.CHERRY_LOG, Material.CHERRY_STAIRS, Material.CHERRY_FENCE, Material.PINK_STAINED_GLASS);
            case "okyanus" -> new TemaPalet(Material.PRISMARINE_BRICKS, Material.SEA_LANTERN, Material.WARPED_PLANKS, Material.WARPED_STEM, Material.PRISMARINE_BRICK_STAIRS, Material.WARPED_FENCE, Material.CYAN_STAINED_GLASS);
            case "altin" -> new TemaPalet(Material.POLISHED_BLACKSTONE_BRICKS, Material.GOLD_BLOCK, Material.DARK_OAK_PLANKS, Material.DARK_OAK_LOG, Material.POLISHED_BLACKSTONE_BRICK_STAIRS, Material.DARK_OAK_FENCE, Material.YELLOW_STAINED_GLASS);
            case "volkan" -> new TemaPalet(Material.BLACKSTONE, Material.MAGMA_BLOCK, Material.CRIMSON_PLANKS, Material.BASALT, Material.BLACKSTONE_STAIRS, Material.CRIMSON_FENCE, Material.RED_STAINED_GLASS);
            default -> new TemaPalet(Material.STONE_BRICKS, Material.CHISELED_STONE_BRICKS, Material.SPRUCE_PLANKS, Material.DARK_OAK_LOG, Material.STONE_BRICK_STAIRS, Material.SPRUCE_FENCE, Material.LIGHT_BLUE_STAINED_GLASS);
        };
    }
    private void adaAltiKaya(World w, int cx, int cy, int cz, int yaricap, int derinlik, Material anaBlok) {
        Random r = new Random(cx * 41L + cz * 17L);
        for (int y = 0; y < derinlik; y++) {
            double oran = Math.pow(1.0 - ((double) y / derinlik), 0.72);
            int rKat = (int) Math.ceil(yaricap * oran);
            for (int x = -rKat; x <= rKat; x++) {
                for (int z = -rKat; z <= rKat; z++) {
                    double gurultu = (r.nextDouble() * 2.0) - 1.0;
                    if (Math.sqrt(x * x + z * z) + gurultu <= yaricap * oran) {
                        Material m = (y < 2) ? anaBlok : (r.nextInt(3) == 0 ? Material.ANDESITE : (r.nextInt(2) == 0 ? Material.STONE : Material.COBBLESTONE));
                        w.getBlockAt(cx + x, cy - 2 - y, cz + z).setType(m);
                    }
                }
            }
        }
    }

    private void merdivenKoy(World w, int x, int y, int z, Material mat, BlockFace yon) {
        Block b = w.getBlockAt(x, y, z);
        b.setType(mat, false);
        if (b.getBlockData() instanceof Stairs st) {
            st.setFacing(yon);
            st.setHalf(Bisected.Half.BOTTOM);
            b.setBlockData(st, false);
        }
    }

    private void haritayiInsaEt(Player p, Location m, String arenaAdi, int takimSayisi, String tema) {
        World w = m.getWorld();
        int mx = m.getBlockX(), my = m.getBlockY(), mz = m.getBlockZ();
        TemaPalet tp = temaSec(tema);

        p.performCommand("bw olustur " + arenaAdi);

        // 1. Parkurlu & Vitray Camli Bekleme Lobisi (Y+50)
        int ly = my + 50;
        for (int x = -12; x <= 12; x++) {
            for (int z = -12; z <= 12; z++) {
                boolean kenar = (Math.abs(x) == 12 || Math.abs(z) == 12);
                w.getBlockAt(mx + x, ly - 1, mz + z).setType(kenar ? Material.QUARTZ_BLOCK : ((x + z) % 2 == 0 ? Material.WHITE_STAINED_GLASS : tp.cam()));
                if (kenar) {
                    for (int y = 0; y <= 3; y++) w.getBlockAt(mx + x, ly + y, mz + z).setType(y == 3 ? Material.SEA_LANTERN : Material.WHITE_STAINED_GLASS_PANE);
                }
            }
        }
        // Lobi Ici Mini Parkur Basamaklari
        w.getBlockAt(mx + 4, ly, mz).setType(Material.GOLD_BLOCK);
        w.getBlockAt(mx + 6, ly + 1, mz + 2).setType(Material.EMERALD_BLOCK);
        w.getBlockAt(mx + 4, ly + 2, mz + 5).setType(Material.DIAMOND_BLOCK);
        w.getBlockAt(mx, ly + 3, mz + 6).setType(Material.BEACON);

        p.teleport(new Location(w, mx + 0.5, ly + 1, mz + 0.5));
        p.performCommand("bw lobi " + arenaAdi);

        // 2. Devasa Hypixel Merkez Adasi (Mid - Yaricap 22 + Yari Kopruler)
        adaAltiKaya(w, mx, my, mz, 22, 28, tp.ana());
        for (int x = -22; x <= 22; x++) {
            for (int z = -22; z <= 22; z++) {
                double dist = Math.sqrt(x * x + z * z);
                if (dist <= 22.2) {
                    Material zemin = dist < 8 ? tp.sus() : (dist > 18.5 ? tp.ahsap() : ((x + z) % 3 == 0 ? Material.ANDESITE : tp.ana()));
                    w.getBlockAt(mx + x, my - 1, mz + z).setType(zemin);
                    if (dist >= 21.2 && (x + z) % 2 == 0) {
                        w.getBlockAt(mx + x, my, mz + z).setType(tp.ana());
                        w.getBlockAt(mx + x, my + 1, mz + z).setType(tp.cit());
                        if ((x + z) % 4 == 0) w.getBlockAt(mx + x, my + 2, mz + z).setType(Material.LANTERN);
                    }
                }
            }
        }

        // Orta Adadan 4 Yone Uzanan Hypixel Yari-Kopruleri
        for (int i = 22; i <= 28; i++) {
            for (int wK = -1; wK <= 1; wK++) {
                Material mK = (i == 28 && wK != 0) ? Material.AIR : ((i + wK) % 2 == 0 ? tp.ahsap() : tp.ana());
                w.getBlockAt(mx + wK, my - 1, mz - i).setType(mK);
                w.getBlockAt(mx + wK, my - 1, mz + i).setType(mK);
                w.getBlockAt(mx + i, my - 1, mz + wK).setType(mK);
                w.getBlockAt(mx - i, my - 1, mz + wK).setType(mK);
            }
        }

        // Merkez Saat Kulesi
        List<int[]> kuleSutun = List.of(new int[]{5, 5}, new int[]{-5, 5}, new int[]{5, -5}, new int[]{-5, -5});
        for (int[] ks : kuleSutun) {
            int kx = Array.getInt(ks, 0), kz = Array.getInt(ks, 1);
            for (int y = 0; y <= 14; y++) w.getBlockAt(mx + kx, my + y, mz + kz).setType(tp.kutuk());
        }
        for (int x = -6; x <= 6; x++) {
            for (int z = -6; z <= 6; z++) {
                w.getBlockAt(mx + x, my + 8, mz + z).setType(tp.ahsap());
                if (Math.abs(x) <= 5 && Math.abs(z) <= 5) w.getBlockAt(mx + x, my + 15, mz + z).setType(tp.ana());
                if (Math.abs(x) <= 3 && Math.abs(z) <= 3) w.getBlockAt(mx + x, my + 16, mz + z).setType(tp.sus());
                if (Math.abs(x) <= 1 && Math.abs(z) <= 1) w.getBlockAt(mx + x, my + 17, mz + z).setType(Material.GOLD_BLOCK);
            }
        }
        w.getBlockAt(mx, my + 18, mz).setType(Material.BEACON);

        // 4 Zumrut Sunagi
        List<int[]> zumrutNoktalar = List.of(new int[]{13, 13}, new int[]{-13, 13}, new int[]{13, -13}, new int[]{-13, -13});
        for (int[] zn : zumrutNoktalar) {
            int zx = mx + Array.getInt(zn, 0), zz = mz + Array.getInt(zn, 1);
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    w.getBlockAt(zx + dx, my - 1, zz + dz).setType((dx == 0 && dz == 0) ? Material.EMERALD_BLOCK : tp.sus());
                    if (Math.abs(dx) == 1 && Math.abs(dz) == 1) {
                        w.getBlockAt(zx + dx, my, zz + dz).setType(tp.cit());
                        w.getBlockAt(zx + dx, my + 1, zz + dz).setType(Material.LANTERN);
                    }
                }
            }
            p.teleport(new Location(w, zx + 0.5, my, zz + 0.5));
            p.performCommand("bw jenerator " + arenaAdi + " zumrut");
        }
        p.teleport(new Location(w, mx + 0.5, my + 20, mz + 0.5));
        p.performCommand("bw izleyici " + arenaAdi);
        int elmasUzaklik = (takimSayisi == 12) ? 58 : 48;
        List<int[]> elmasAdalar = List.of(
            new int[]{elmasUzaklik, elmasUzaklik}, new int[]{-elmasUzaklik, elmasUzaklik},
            new int[]{elmasUzaklik, -elmasUzaklik}, new int[]{-elmasUzaklik, -elmasUzaklik}
        );
        for (int[] ea : elmasAdalar) {
            int ex = mx + Array.getInt(ea, 0), ez = mz + Array.getInt(ea, 1);
            adaAltiKaya(w, ex, my, ez, 7, 14, tp.ana());
            for (int x = -6; x <= 6; x++) {
                for (int z = -6; z <= 6; z++) {
                    int mDist = Math.abs(x) + Math.abs(z);
                    if (mDist <= 8) {
                        w.getBlockAt(ex + x, my - 1, ez + z).setType(mDist <= 3 ? tp.sus() : tp.ana());
                        if (mDist <= 2) w.getBlockAt(ex + x, my, ez + z).setType(tp.ahsap());
                    }
                }
            }
            w.getBlockAt(ex, my, ez).setType(Material.DIAMOND_BLOCK);
            List<int[]> sutun = List.of(new int[]{3, 3}, new int[]{-3, 3}, new int[]{3, -3}, new int[]{-3, -3});
            for (int[] s : sutun) {
                int sx = Array.getInt(s, 0), sz = Array.getInt(s, 1);
                for (int y = 1; y <= 5; y++) w.getBlockAt(ex + sx, my + y, ez + sz).setType(tp.kutuk());
            }
            for (int x = -3; x <= 3; x++) {
                for (int z = -3; z <= 3; z++) w.getBlockAt(ex + x, my + 6, ez + z).setType(tp.ana());
            }
            w.getBlockAt(ex, my + 7, ez).setType(Material.SEA_LANTERN);
            p.teleport(new Location(w, ex + 0.5, my + 1, ez + 0.5));
            p.performCommand("bw jenerator " + arenaAdi + " elmas");
        }

        double yaricap = (takimSayisi == 12) ? 94.0 : ((takimSayisi == 8) ? 76.0 : 66.0);
        for (int i = 0; i < takimSayisi; i++) {
            TakimBilgi tb = tumTakimlar.get(i);
            double aci = (2.0 * Math.PI * i) / takimSayisi;
            int ax = mx + (int) Math.round(Math.sin(aci) * yaricap);
            int az = mz - (int) Math.round(Math.cos(aci) * yaricap);

            double merkezeX = mx - ax;
            double merkezeZ = mz - az;
            BlockFace yon;
            if (Math.abs(merkezeX) > Math.abs(merkezeZ)) {
                yon = (merkezeX > 0) ? BlockFace.EAST : BlockFace.WEST;
            } else {
                yon = (merkezeZ > 0) ? BlockFace.SOUTH : BlockFace.NORTH;
            }

            takimAdasiInsa(p, w, ax, my, az, arenaAdi, tb, yon, tp);
        }

        p.teleport(new Location(w, mx + 0.5, ly + 1, mz + 0.5));
    }

    private void takimAdasiInsa(Player p, World w, int ax, int ay, int az, String arena, TakimBilgi tb, BlockFace yon, TemaPalet tp) {
        int dx = yon.getModX();
        int dz = yon.getModZ();
        int rx = -dz;
        int rz = dx;

        adaAltiKaya(w, ax, ay, az, 11, 18, tp.ana());

        for (int ileri = -10; ileri <= 10; ileri++) {
            for (int yan = -8; yan <= 8; yan++) {
                if (Math.abs(ileri) >= 9 && Math.abs(yan) >= 7) continue;
                int bx = ax + dx * ileri + rx * yan;
                int bz = az + dz * ileri + rz * yan;
                boolean disCerceve = (Math.abs(ileri) == 10 || Math.abs(yan) == 8);
                w.getBlockAt(bx, ay - 1, bz).setType(disCerceve ? tp.ana() : ((ileri + yan) % 2 == 0 ? tp.ahsap() : tp.sus()));
            }
        }

        for (int ileri = 11; ileri <= 14; ileri++) {
            for (int yan = -1; yan <= 1; yan++) {
                if (ileri == 14 && yan != 0) continue;
                w.getBlockAt(ax + dx * ileri + rx * yan, ay - 1, az + dz * ileri + rz * yan).setType((ileri + yan) % 2 == 0 ? tp.ahsap() : tp.ana());
            }
        }

        for (int ileri = -10; ileri <= -3; ileri++) {
            for (int yan = -7; yan <= 7; yan++) {
                int bx = ax + dx * ileri + rx * yan;
                int bz = az + dz * ileri + rz * yan;
                boolean arkaDuvar = (ileri == -10);
                boolean yanDuvar = (Math.abs(yan) == 7);
                boolean onSutun = (ileri == -3 && (Math.abs(yan) == 7 || Math.abs(yan) == 3));

                if (arkaDuvar || yanDuvar || onSutun) {
                    for (int y = 0; y <= 4; y++) {
                        Material m = (yanDuvar && (ileri == -10 || ileri == -3)) ? tp.kutuk() : (y == 2 ? tb.kil() : tp.ana());
                        w.getBlockAt(bx, ay + y, bz).setType(m);
                    }
                }
                w.getBlockAt(bx, ay + 5, bz).setType(tp.ahsap());
                if (ileri == -3 && Math.abs(yan) < 7) w.getBlockAt(bx, ay + 6, bz).setType(tp.cit());

                int catiYuk = 6 + (7 - Math.abs(yan)) / 2;
                if (ileri <= -5) {
                    w.getBlockAt(bx, ay + catiYuk, bz).setType(Math.abs(yan) % 2 == 0 ? tb.kil() : tb.yun());
                }
            }
        }

        for (int basamak = 0; basamak < 6; basamak++) {
            int my = ay + basamak;
            int mi = -8 + basamak;
            merdivenKoy(w, ax + dx * mi + rx * 6, my, az + dz * mi + rz * 6, tp.merdiven(), yon);
            merdivenKoy(w, ax + dx * mi - rx * 6, my, az + dz * mi - rz * 6, tp.merdiven(), yon);
        }

        int fx = ax - dx * 8;
        int fz = az - dz * 8;
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                int px = fx + dx * i + rx * j;
                int pz = fz + dz * i + rz * j;
                w.getBlockAt(px, ay - 1, pz).setType((i == 0 && j == 0) ? Material.IRON_BLOCK : Material.POLISHED_ANDESITE);
                if (Math.abs(i) == 1 || Math.abs(j) == 1) w.getBlockAt(px, ay, pz).setType(Material.SMOOTH_STONE_SLAB);
            }
        }
        w.getBlockAt(fx, ay + 3, fz).setType(Material.IRON_BARS);
        w.getBlockAt(fx, ay + 4, fz).setType(Material.LANTERN);
        p.teleport(new Location(w, fx + 0.5, ay + 0.5, fz + 0.5));
        p.performCommand("bw jenerator " + arena + " demir");
        p.performCommand("bw jenerator " + arena + " altin");

        Location dogusLoc = new Location(w, ax - dx * 4 + 0.5, ay, az - dz * 4 + 0.5);
        dogusLoc.setDirection(new Vector(dx, 0, dz));
        p.teleport(dogusLoc);
        p.performCommand("bw takim " + arena + " " + tb.ad() + " dogus");

        w.getBlockAt(ax - dx * 2 + rx * 6, ay, az - dz * 2 + rz * 6).setType(Material.CHEST);
        w.getBlockAt(ax - dx * 2 - rx * 6, ay, az - dz * 2 - rz * 6).setType(Material.ENDER_CHEST);

        int sagX = ax + dx * 1 + rx * 6;
        int sagZ = az + dz * 1 + rz * 6;
        w.getBlockAt(sagX + rx, ay, sagZ + rz).setType(tp.ana());
        w.getBlockAt(sagX + rx, ay + 1, sagZ + rz).setType(tb.yun());
        w.getBlockAt(sagX + rx, ay + 2, sagZ + rz).setType(tp.ana());
        w.getBlockAt(sagX, ay + 2, sagZ).setType(Material.LANTERN);
        Location marketLoc = new Location(w, sagX + 0.5, ay, sagZ + 0.5);
        marketLoc.setDirection(new Vector(-rx, 0, -rz));
        p.teleport(marketLoc);
        p.performCommand("bw marketkoy");

        int solX = ax + dx * 1 - rx * 6;
        int solZ = az + dz * 1 - rz * 6;
        w.getBlockAt(solX - rx, ay, solZ - rz).setType(tp.ana());
        w.getBlockAt(solX - rx, ay + 1, solZ - rz).setType(tb.yun());
        w.getBlockAt(solX - rx, ay + 2, solZ - rz).setType(tp.ana());
        w.getBlockAt(solX, ay + 2, solZ).setType(Material.LANTERN);
        Location yuksLoc = new Location(w, solX + 0.5, ay, solZ + 0.5);
        yuksLoc.setDirection(new Vector(rx, 0, rz));
        p.teleport(yuksLoc);
        p.performCommand("bw yukseltmekoy");

        int yx = ax + dx * 6;
        int yz = az + dz * 6;
        for (int i = -1; i <= 2; i++) {
            for (int j = -1; j <= 1; j++) {
                w.getBlockAt(yx + dx * i + rx * j, ay - 1, yz + dz * i + rz * j).setType(tb.yun());
            }
        }
        Block ayak = w.getBlockAt(yx, ay, yz);
        Block bas = w.getBlockAt(yx + dx, ay, yz + dz);
        ayak.setType(tb.yatak(), false);
        bas.setType(tb.yatak(), false);
        if (ayak.getBlockData() instanceof Bed bAyak && bas.getBlockData() instanceof Bed bBas) {
            bAyak.setPart(Bed.Part.FOOT);
            bAyak.setFacing(yon);
            ayak.setBlockData(bAyak, false);
            bBas.setPart(Bed.Part.HEAD);
            bBas.setFacing(yon);
            bas.setBlockData(bBas, false);
        }
        p.teleport(new Location(w, yx + 0.5, ay, yz + 0.5));
        p.performCommand("bw takim " + arena + " " + tb.ad() + " yatak");

        for (int yan : List.of(-8, 8)) {
            int bx = ax + dx * 8 + rx * yan;
            int bz = az + dz * 8 + rz * yan;
            w.getBlockAt(bx, ay, bz).setType(tp.kutuk());
            w.getBlockAt(bx, ay + 1, bz).setType(tp.cit());
            w.getBlockAt(bx, ay + 2, bz).setType(tb.bayrak());
        }
    }
}
