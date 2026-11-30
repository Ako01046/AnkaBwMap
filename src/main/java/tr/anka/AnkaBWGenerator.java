package tr.anka;

import org.bukkit.*;
import org.bukkit.block.*;
import org.bukkit.block.data.Bisected;
import org.bukkit.block.data.type.Bed;
import org.bukkit.block.data.type.Slab;
import org.bukkit.block.data.type.Stairs;
import org.bukkit.boss.*;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;
import java.lang.reflect.Array;
import java.util.*;

public class AnkaBWGenerator extends JavaPlugin implements CommandExecutor, TabCompleter {

    record TakimBilgi(String ad, Material yun, Material kil, Material yatak, Material bayrak) {}
    record TemaPalet(Material ana, Material kirik, Material sus, Material ahsap, Material kutuk, Material merdiven, Material basamak, Material cit, Material cam) {}
    record AdaKonum(int x, int z, BlockFace yon) {}

    private final Map<String, Location> kayitliMerkezler = new HashMap<>();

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
        if (a.size() == 1) liste.addAll(List.of("solo1", "solo2", "duo1", "trio1", "4v4_1", "duello1", "temizle"));
        else if (a.size() == 2) {
            if (a.get(0).equalsIgnoreCase("temizle")) liste.addAll(kayitliMerkezler.keySet());
            else liste.addAll(List.of("solo", "duo", "trio", "4v4", "duello"));
        } else if (a.size() == 3) {
            liste.addAll(List.of("hypixel", "col", "buz", "nether", "orman", "end", "japon", "okyanus", "altin", "volkan"));
        }
        String son = a.get(a.size() - 1).toLowerCase();
        return liste.stream().filter(s -> s.startsWith(son)).toList();
    }
    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String... args) {
        if (!(sender instanceof Player p)) return true;
        String prf = "§8[§6AnkaBWGen v20§8] ";
        if (!p.isOp()) { p.sendMessage(prf + "§cYetkin yok!"); return true; }

        List<String> a = Arrays.asList(args);
        if (a.isEmpty()) {
            p.sendMessage(prf + "§e/bwolustur <arena> [solo|duo|trio|4v4|duello] [tema]");
            p.sendMessage(prf + "§e/bwolustur temizle <arena> §7- Harita alanini tamamen temizler");
            return true;
        }

        if (a.get(0).equalsIgnoreCase("temizle") && a.size() >= 2) {
            Location m = kayitliMerkezler.remove(a.get(1).toLowerCase());
            if (m == null) { p.sendMessage(prf + "§cKayitli harita bulunamadi!"); return true; }
            p.sendMessage(prf + "§eHarita alani temizleniyor...");
            for (int x = -140; x <= 140; x++) {
                for (int z = -140; z <= 140; z++) {
                    for (int y = 45; y <= 145; y++) {
                        Block b = m.getWorld().getBlockAt(m.getBlockX() + x, y, m.getBlockZ() + z);
                        if (b.getType() != Material.AIR) b.setType(Material.AIR, false);
                    }
                }
            }
            p.performCommand("bw koylusil");
            p.sendMessage(prf + "§aHarita tamamen temizlendi!");
            return true;
        }

        String arenaAdi = a.get(0).toLowerCase();
        String mod = a.size() >= 2 ? a.get(1).toLowerCase() : "solo";
        String tema = a.size() >= 3 ? a.get(2).toLowerCase() : "hypixel";
        Location merkez = p.getLocation().getBlock().getLocation();
        merkez.setY(80);
        kayitliMerkezler.put(arenaAdi, merkez.clone());

        haritayiAsenkronInsaEt(p, merkez, arenaAdi, mod, tema);
        return true;
    }

    private TemaPalet temaSec(String tema) {
        return switch (tema) {
            case "col" -> new TemaPalet(Material.SMOOTH_SANDSTONE, Material.SANDSTONE, Material.CHISELED_SANDSTONE, Material.ACACIA_PLANKS, Material.STRIPPED_ACACIA_LOG, Material.SANDSTONE_STAIRS, Material.SMOOTH_SANDSTONE_SLAB, Material.ACACIA_FENCE, Material.ORANGE_STAINED_GLASS);
            case "buz" -> new TemaPalet(Material.PACKED_ICE, Material.SNOW_BLOCK, Material.BLUE_ICE, Material.SPRUCE_PLANKS, Material.SPRUCE_LOG, Material.SPRUCE_STAIRS, Material.SPRUCE_SLAB, Material.SPRUCE_FENCE, Material.LIGHT_BLUE_STAINED_GLASS);
            case "nether" -> new TemaPalet(Material.NETHER_BRICKS, Material.CRACKED_NETHER_BRICKS, Material.CHISELED_NETHER_BRICKS, Material.CRIMSON_PLANKS, Material.CRIMSON_STEM, Material.NETHER_BRICK_STAIRS, Material.NETHER_BRICK_SLAB, Material.NETHER_BRICK_FENCE, Material.RED_STAINED_GLASS);
            case "orman" -> new TemaPalet(Material.MOSSY_STONE_BRICKS, Material.COBBLESTONE, Material.MOSS_BLOCK, Material.JUNGLE_PLANKS, Material.JUNGLE_LOG, Material.MOSSY_STONE_BRICK_STAIRS, Material.MOSSY_STONE_BRICK_SLAB, Material.JUNGLE_FENCE, Material.GREEN_STAINED_GLASS);
            case "end" -> new TemaPalet(Material.END_STONE_BRICKS, Material.END_STONE, Material.PURPUR_PILLAR, Material.PURPUR_BLOCK, Material.OBSIDIAN, Material.PURPUR_STAIRS, Material.PURPUR_SLAB, Material.END_ROD, Material.PURPLE_STAINED_GLASS);
            case "japon" -> new TemaPalet(Material.DARK_PRISMARINE, Material.PRISMARINE, Material.POLISHED_BLACKSTONE_BRICKS, Material.CHERRY_PLANKS, Material.CHERRY_LOG, Material.CHERRY_STAIRS, Material.CHERRY_SLAB, Material.CHERRY_FENCE, Material.PINK_STAINED_GLASS);
            case "okyanus" -> new TemaPalet(Material.PRISMARINE_BRICKS, Material.DARK_PRISMARINE, Material.SEA_LANTERN, Material.WARPED_PLANKS, Material.WARPED_STEM, Material.PRISMARINE_BRICK_STAIRS, Material.PRISMARINE_BRICK_SLAB, Material.WARPED_FENCE, Material.CYAN_STAINED_GLASS);
            case "altin" -> new TemaPalet(Material.POLISHED_BLACKSTONE_BRICKS, Material.CRACKED_POLISHED_BLACKSTONE_BRICKS, Material.GOLD_BLOCK, Material.DARK_OAK_PLANKS, Material.DARK_OAK_LOG, Material.POLISHED_BLACKSTONE_BRICK_STAIRS, Material.POLISHED_BLACKSTONE_BRICK_SLAB, Material.DARK_OAK_FENCE, Material.YELLOW_STAINED_GLASS);
            case "volkan" -> new TemaPalet(Material.BLACKSTONE, Material.MAGMA_BLOCK, Material.GILDED_BLACKSTONE, Material.CRIMSON_PLANKS, Material.BASALT, Material.BLACKSTONE_STAIRS, Material.BLACKSTONE_SLAB, Material.CRIMSON_FENCE, Material.RED_STAINED_GLASS);
            default -> new TemaPalet(Material.STONE_BRICKS, Material.CRACKED_STONE_BRICKS, Material.CHISELED_STONE_BRICKS, Material.SPRUCE_PLANKS, Material.DARK_OAK_LOG, Material.STONE_BRICK_STAIRS, Material.STONE_BRICK_SLAB, Material.SPRUCE_FENCE, Material.LIGHT_BLUE_STAINED_GLASS);
        };
    }

    private void adaAltiKaya(World w, int cx, int cy, int cz, int yaricap, int derinlik, TemaPalet tp) {
        Random r = new Random(cx * 41L + cz * 17L);
        for (int y = 0; y < derinlik; y++) {
            double oran = Math.pow(1.0 - ((double) y / derinlik), 0.72);
            int rKat = (int) Math.ceil(yaricap * oran);
            for (int x = -rKat; x <= rKat; x++) {
                for (int z = -rKat; z <= rKat; z++) {
                    double gurultu = (r.nextDouble() * 1.8) - 0.9;
                    if (Math.sqrt(x * x + z * z) + gurultu <= yaricap * oran) {
                        Material m = (y < 2) ? (r.nextInt(3) == 0 ? tp.kirik() : tp.ana())
                                   : (r.nextInt(3) == 0 ? Material.ANDESITE : (r.nextInt(2) == 0 ? Material.STONE : Material.COBBLESTONE));
                        w.getBlockAt(cx + x, cy - 2 - y, cz + z).setType(m, false);
                    }
                }
            }
        }
    }

    private void merdivenKoy(World w, int x, int y, int z, Material mat, BlockFace yon, boolean ters) {
        Block b = w.getBlockAt(x, y, z);
        b.setType(mat, false);
        if (b.getBlockData() instanceof Stairs st) {
            st.setFacing(yon);
            st.setHalf(ters ? Bisected.Half.TOP : Bisected.Half.BOTTOM);
            b.setBlockData(st, false);
        }
    }

    private void yarimBlokKoy(World w, int x, int y, int z, Material mat, boolean ust) {
        Block b = w.getBlockAt(x, y, z);
        b.setType(mat, false);
        if (b.getBlockData() instanceof Slab sl) {
            sl.setType(ust ? Slab.Type.TOP : Slab.Type.BOTTOM);
            b.setBlockData(sl, false);
        }
    }

    private void araAdacikInsa(World w, int cx, int cy, int cz, TemaPalet tp) {
        adaAltiKaya(w, cx, cy, cz, 4, 8, tp);
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                if (Math.abs(x) + Math.abs(z) <= 4) {
                    w.getBlockAt(cx + x, cy - 1, cz + z).setType((x + z) % 2 == 0 ? tp.ana() : tp.kirik(), false);
                }
            }
        }
        w.getBlockAt(cx, cy, cz).setType(tp.cit(), false);
        w.getBlockAt(cx, cy + 1, cz).setType(Material.LANTERN, false);
    }
    private List<AdaKonum> adaKonumlariHesapla(int mx, int mz, String mod) {
        List<AdaKonum> liste = new ArrayList<>();
        if (mod.equals("duello")) {
            liste.add(new AdaKonum(mx, mz - 64, BlockFace.SOUTH));
            liste.add(new AdaKonum(mx, mz + 64, BlockFace.NORTH));
        } else if (mod.equals("solo")) {
            int uzak = 114;
            int aralik = 54;
            for (int k : List.of(-aralik, 0, aralik)) liste.add(new AdaKonum(mx + k, mz - uzak, BlockFace.SOUTH));
            for (int k : List.of(-aralik, 0, aralik)) liste.add(new AdaKonum(mx + uzak, mz + k, BlockFace.WEST));
            for (int k : List.of(aralik, 0, -aralik)) liste.add(new AdaKonum(mx + k, mz + uzak, BlockFace.NORTH));
            for (int k : List.of(aralik, 0, -aralik)) liste.add(new AdaKonum(mx - uzak, mz + k, BlockFace.EAST));
        } else if (mod.equals("duo")) {
            int uzak = 90;
            int aralik = 36;
            for (int k : List.of(-aralik, aralik)) liste.add(new AdaKonum(mx + k, mz - uzak, BlockFace.SOUTH));
            for (int k : List.of(-aralik, aralik)) liste.add(new AdaKonum(mx + uzak, mz + k, BlockFace.WEST));
            for (int k : List.of(aralik, -aralik)) liste.add(new AdaKonum(mx + k, mz + uzak, BlockFace.NORTH));
            for (int k : List.of(aralik, -aralik)) liste.add(new AdaKonum(mx - uzak, mz + k, BlockFace.EAST));
        } else {
            int uzak = 74;
            liste.add(new AdaKonum(mx, mz - uzak, BlockFace.SOUTH));
            liste.add(new AdaKonum(mx, mz + uzak, BlockFace.NORTH));
            liste.add(new AdaKonum(mx + uzak, mz, BlockFace.WEST));
            liste.add(new AdaKonum(mx - uzak, mz, BlockFace.EAST));
        }
        return liste;
    }

    private void haritayiAsenkronInsaEt(Player p, Location m, String arenaAdi, String mod, String tema) {
        World w = m.getWorld();
        int mx = m.getBlockX(), my = m.getBlockY(), mz = m.getBlockZ();
        TemaPalet tp = temaSec(tema);
        List<AdaKonum> takimKonumlari = adaKonumlariHesapla(mx, mz, mod);
        int toplamAsama = takimKonumlari.size() + 3;

        BossBar bar = Bukkit.createBossBar("§6§lAnkaBWGen §8| §e" + arenaAdi.toUpperCase() + " Insa Ediliyor...", BarColor.YELLOW, BarStyle.SEGMENTED_10);
        bar.addPlayer(p);

        new BukkitRunnable() {
            int asama = 0;

            @Override
            public void run() {
                if (!p.isOnline()) { bar.removeAll(); cancel(); return; }
                bar.setProgress(Math.min(1.0, (double) (asama + 1) / toplamAsama));

                if (asama == 0) {
                    p.performCommand("bw olustur " + arenaAdi);
                    lobiVeMerkezInsa(p, w, mx, my, mz, arenaAdi, tp);
                    w.playSound(m, Sound.BLOCK_ANVIL_USE, 1f, 1.2f);
                } else if (asama == 1) {
                    elmasAdalariInsa(p, w, mx, my, mz, arenaAdi, mod, tp);
                    w.playSound(m, Sound.BLOCK_NOTE_BLOCK_PLING, 1f, 1.5f);
                } else if (asama == 2) {
                    for (int k : List.of(-44, 44)) {
                        araAdacikInsa(w, mx + k, my, mz, tp);
                        araAdacikInsa(w, mx, my, mz + k, tp);
                    }
                } else if (asama - 3 < takimKonumlari.size()) {
                    int idx = asama - 3;
                    AdaKonum ak = takimKonumlari.get(idx);
                    TakimBilgi tb = tumTakimlar.get(idx);
                    takimAdasiInsa(p, w, ak.x(), my, ak.z(), arenaAdi, tb, ak.yon(), tp);
                    bar.setTitle("§6§lAnkaBWGen §8| §aAda: §f" + tb.ad().toUpperCase() + " §7(" + (idx + 1) + "/" + takimKonumlari.size() + ")");
                } else {
                    bar.removeAll();
                    p.teleport(new Location(w, mx + 0.5, my + 53, mz + 0.5));
                    p.sendMessage("§8[§6AnkaBWGen§8] §a§lHARITA HAZIR! §e/bw katil " + arenaAdi + " §ayazarak oynayabilirsin!");
                    p.playSound(p.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1f, 1f);
                    cancel();
                }
                asama++;
            }
        }.runTaskTimer(this, 1L, 4L);
    }

    private void lobiVeMerkezInsa(Player p, World w, int mx, int my, int mz, String arenaAdi, TemaPalet tp) {
        int ly = my + 52;
        for (int x = -12; x <= 12; x++) {
            for (int z = -12; z <= 12; z++) {
                boolean kenar = (Math.abs(x) == 12 || Math.abs(z) == 12);
                w.getBlockAt(mx + x, ly - 1, mz + z).setType(kenar ? Material.QUARTZ_BLOCK : ((x + z) % 2 == 0 ? Material.WHITE_STAINED_GLASS : tp.cam()), false);
                if (kenar) {
                    for (int y = 0; y <= 3; y++) w.getBlockAt(mx + x, ly + y, mz + z).setType(y == 3 ? Material.SEA_LANTERN : Material.WHITE_STAINED_GLASS_PANE, false);
                }
            }
        }
        w.getBlockAt(mx + 4, ly, mz).setType(Material.GOLD_BLOCK, false);
        w.getBlockAt(mx + 6, ly + 1, mz + 2).setType(Material.EMERALD_BLOCK, false);
        w.getBlockAt(mx + 4, ly + 2, mz + 5).setType(Material.DIAMOND_BLOCK, false);
        w.getBlockAt(mx, ly + 3, mz + 6).setType(Material.BEACON, false);

        p.teleport(new Location(w, mx + 0.5, ly + 1, mz + 0.5));
        p.performCommand("bw lobi " + arenaAdi);

        adaAltiKaya(w, mx, my, mz, 22, 28, tp);
        Random r = new Random(mx * 19L + mz);
        for (int x = -22; x <= 22; x++) {
            for (int z = -22; z <= 22; z++) {
                double dist = Math.sqrt(x * x + z * z);
                if (dist <= 22.2) {
                    Material zemin = dist < 8 ? tp.sus() : (dist > 18.5 ? tp.ahsap() : (r.nextInt(4) == 0 ? tp.kirik() : tp.ana()));
                    w.getBlockAt(mx + x, my - 1, mz + z).setType(zemin, false);
                    if (dist >= 21.2 && (x + z) % 2 == 0) {
                        w.getBlockAt(mx + x, my, mz + z).setType(tp.ana(), false);
                        w.getBlockAt(mx + x, my + 1, mz + z).setType(tp.cit(), false);
                        if ((x + z) % 4 == 0) w.getBlockAt(mx + x, my + 2, mz + z).setType(Material.LANTERN, false);
                    }
                }
            }
        }

        for (int i = 22; i <= 29; i++) {
            for (int wK = -1; wK <= 1; wK++) {
                if (i == 29 && wK != 0) continue;
                Material mK = (i + wK) % 2 == 0 ? tp.ahsap() : tp.ana();
                w.getBlockAt(mx + wK, my - 1, mz - i).setType(mK, false);
                w.getBlockAt(mx + wK, my - 1, mz + i).setType(mK, false);
                w.getBlockAt(mx + i, my - 1, mz + wK).setType(mK, false);
                w.getBlockAt(mx - i, my - 1, mz + wK).setType(mK, false);
            }
        }

        List<int[]> kuleSutun = List.of(new int[]{5, 5}, new int[]{-5, 5}, new int[]{5, -5}, new int[]{-5, -5});
        for (int[] ks : kuleSutun) {
            int kx = Array.getInt(ks, 0), kz = Array.getInt(ks, 1);
            for (int y = 0; y <= 14; y++) w.getBlockAt(mx + kx, my + y, mz + kz).setType(tp.kutuk(), false);
        }
        for (int x = -6; x <= 6; x++) {
            for (int z = -6; z <= 6; z++) {
                w.getBlockAt(mx + x, my + 8, mz + z).setType(tp.ahsap(), false);
                if (Math.abs(x) <= 5 && Math.abs(z) <= 5) w.getBlockAt(mx + x, my + 15, mz + z).setType(tp.ana(), false);
                if (Math.abs(x) <= 3 && Math.abs(z) <= 3) w.getBlockAt(mx + x, my + 16, mz + z).setType(tp.sus(), false);
                if (Math.abs(x) <= 1 && Math.abs(z) <= 1) w.getBlockAt(mx + x, my + 17, mz + z).setType(Material.GOLD_BLOCK, false);
            }
        }
        w.getBlockAt(mx, my + 18, mz).setType(Material.BEACON, false);

        List<int[]> zumrutNoktalar = List.of(new int[]{13, 13}, new int[]{-13, 13}, new int[]{13, -13}, new int[]{-13, -13});
        for (int[] zn : zumrutNoktalar) {
            int zx = mx + Array.getInt(zn, 0), zz = mz + Array.getInt(zn, 1);
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    w.getBlockAt(zx + dx, my - 1, zz + dz).setType((dx == 0 && dz == 0) ? Material.EMERALD_BLOCK : tp.sus(), false);
                    if (Math.abs(dx) == 1 && Math.abs(dz) == 1) {
                        w.getBlockAt(zx + dx, my, zz + dz).setType(tp.cit(), false);
                        w.getBlockAt(zx + dx, my + 1, zz + dz).setType(Material.LANTERN, false);
                    }
                }
            }
            p.teleport(new Location(w, zx + 0.5, my, zz + 0.5));
            p.performCommand("bw jenerator " + arenaAdi + " zumrut");
        }
        p.teleport(new Location(w, mx + 0.5, my + 20, mz + 0.5));
        p.performCommand("bw izleyici " + arenaAdi);
    }
    private void elmasAdalariInsa(Player p, World w, int mx, int my, int mz, String arenaAdi, String mod, TemaPalet tp) {
        int elmasUzaklik = mod.equals("solo") ? 64 : (mod.equals("duo") ? 52 : 46);
        List<int[]> elmasAdalar = List.of(
            new int[]{elmasUzaklik, elmasUzaklik}, new int[]{-elmasUzaklik, elmasUzaklik},
            new int[]{elmasUzaklik, -elmasUzaklik}, new int[]{-elmasUzaklik, -elmasUzaklik}
        );
        for (int[] ea : elmasAdalar) {
            int ex = mx + Array.getInt(ea, 0), ez = mz + Array.getInt(ea, 1);
            adaAltiKaya(w, ex, my, ez, 7, 14, tp);
            for (int x = -6; x <= 6; x++) {
                for (int z = -6; z <= 6; z++) {
                    int mDist = Math.abs(x) + Math.abs(z);
                    if (mDist <= 8) {
                        w.getBlockAt(ex + x, my - 1, ez + z).setType(mDist <= 3 ? tp.sus() : tp.ana(), false);
                        if (mDist <= 2) w.getBlockAt(ex + x, my, ez + z).setType(tp.ahsap(), false);
                    }
                }
            }
            w.getBlockAt(ex, my, ez).setType(Material.DIAMOND_BLOCK, false);
            List<int[]> sutun = List.of(new int[]{3, 3}, new int[]{-3, 3}, new int[]{3, -3}, new int[]{-3, -3});
            for (int[] s : sutun) {
                int sx = Array.getInt(s, 0), sz = Array.getInt(s, 1);
                for (int y = 1; y <= 5; y++) w.getBlockAt(ex + sx, my + y, ez + sz).setType(tp.kutuk(), false);
            }
            for (int x = -3; x <= 3; x++) {
                for (int z = -3; z <= 3; z++) w.getBlockAt(ex + x, my + 6, ez + z).setType(tp.ana(), false);
            }
            w.getBlockAt(ex, my + 7, ez).setType(Material.SEA_LANTERN, false);
            p.teleport(new Location(w, ex + 0.5, my + 1, ez + 0.5));
            p.performCommand("bw jenerator " + arenaAdi + " elmas");
        }
    }

    private void takimAdasiInsa(Player p, World w, int ax, int ay, int az, String arena, TakimBilgi tb, BlockFace yon, TemaPalet tp) {
        int dx = yon.getModX();
        int dz = yon.getModZ();
        int rx = -dz;
        int rz = dx;

        adaAltiKaya(w, ax, ay, az, 11, 18, tp);

        for (int ileri = -10; ileri <= 10; ileri++) {
            for (int yan = -8; yan <= 8; yan++) {
                if (Math.abs(ileri) >= 9 && Math.abs(yan) >= 7) continue;
                int bx = ax + dx * ileri + rx * yan;
                int bz = az + dz * ileri + rz * yan;
                boolean disCerceve = (Math.abs(ileri) == 10 || Math.abs(yan) == 8);
                w.getBlockAt(bx, ay - 1, bz).setType(disCerceve ? tp.ana() : ((ileri + yan) % 2 == 0 ? tp.ahsap() : tp.sus()), false);
            }
        }

        for (int ileri = 11; ileri <= 14; ileri++) {
            for (int yan = -1; yan <= 1; yan++) {
                if (ileri == 14 && yan != 0) continue;
                w.getBlockAt(ax + dx * ileri + rx * yan, ay - 1, az + dz * ileri + rz * yan).setType((ileri + yan) % 2 == 0 ? tp.ahsap() : tp.ana(), false);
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
                        w.getBlockAt(bx, ay + y, bz).setType(m, false);
                    }
                }
                w.getBlockAt(bx, ay + 5, bz).setType(tp.ahsap(), false);
                if (ileri == -3 && Math.abs(yan) < 7) w.getBlockAt(bx, ay + 6, bz).setType(tp.cit(), false);

                int catiYuk = 6 + (7 - Math.abs(yan)) / 2;
                if (ileri <= -5) {
                    w.getBlockAt(bx, ay + catiYuk, bz).setType(Math.abs(yan) % 2 == 0 ? tb.kil() : tb.yun(), false);
                }
            }
        }

        for (int basamak = 0; basamak < 6; basamak++) {
            int my = ay + basamak;
            int mi = -8 + basamak;
            merdivenKoy(w, ax + dx * mi + rx * 6, my, az + dz * mi + rz * 6, tp.merdiven(), yon, false);
            merdivenKoy(w, ax + dx * mi - rx * 6, my, az + dz * mi - rz * 6, tp.merdiven(), yon, false);
        }

        int fx = ax - dx * 8;
        int fz = az - dz * 8;
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                int px = fx + dx * i + rx * j;
                int pz = fz + dz * i + rz * j;
                w.getBlockAt(px, ay - 1, pz).setType((i == 0 && j == 0) ? Material.IRON_BLOCK : Material.POLISHED_ANDESITE, false);
                if (Math.abs(i) == 1 || Math.abs(j) == 1) yarimBlokKoy(w, px, ay, pz, tp.basamak(), false);
            }
        }
        w.getBlockAt(fx, ay + 3, fz).setType(Material.IRON_BARS, false);
        w.getBlockAt(fx, ay + 4, fz).setType(Material.LANTERN, false);
        p.teleport(new Location(w, fx + 0.5, ay + 0.5, fz + 0.5));
        p.performCommand("bw jenerator " + arena + " demir");
        p.performCommand("bw jenerator " + arena + " altin");

        Location dogusLoc = new Location(w, ax - dx * 4 + 0.5, ay, az - dz * 4 + 0.5);
        dogusLoc.setDirection(new Vector(dx, 0, dz));
        p.teleport(dogusLoc);
        p.performCommand("bw takim " + arena + " " + tb.ad() + " dogus");

        w.getBlockAt(ax - dx * 2 + rx * 6, ay, az - dz * 2 + rz * 6).setType(Material.CHEST, false);
        w.getBlockAt(ax - dx * 2 - rx * 6, ay, az - dz * 2 - rz * 6).setType(Material.ENDER_CHEST, false);

        int sagX = ax + dx * 1 + rx * 6;
        int sagZ = az + dz * 1 + rz * 6;
        w.getBlockAt(sagX + rx, ay, sagZ + rz).setType(tp.ana(), false);
        w.getBlockAt(sagX + rx, ay + 1, sagZ + rz).setType(tb.yun(), false);
        w.getBlockAt(sagX + rx, ay + 2, sagZ + rz).setType(tp.ana(), false);
        w.getBlockAt(sagX, ay + 2, sagZ).setType(Material.LANTERN, false);
        Location marketLoc = new Location(w, sagX + 0.5, ay, sagZ + 0.5);
        marketLoc.setDirection(new Vector(-rx, 0, -rz));
        p.teleport(marketLoc);
        p.performCommand("bw marketkoy");

        int solX = ax + dx * 1 - rx * 6;
        int solZ = az + dz * 1 - rz * 6;
        w.getBlockAt(solX - rx, ay, solZ - rz).setType(tp.ana(), false);
        w.getBlockAt(solX - rx, ay + 1, solZ - rz).setType(tb.yun(), false);
        w.getBlockAt(solX - rx, ay + 2, solZ - rz).setType(tp.ana(), false);
        w.getBlockAt(solX, ay + 2, solZ).setType(Material.LANTERN, false);
        Location yuksLoc = new Location(w, solX + 0.5, ay, solZ + 0.5);
        yuksLoc.setDirection(new Vector(rx, 0, rz));
        p.teleport(yuksLoc);
        p.performCommand("bw yukseltmekoy");

        int yx = ax + dx * 6;
        int yz = az + dz * 6;
        for (int i = -1; i <= 2; i++) {
            for (int j = -1; j <= 1; j++) {
                w.getBlockAt(yx + dx * i + rx * j, ay - 1, yz + dz * i + rz * j).setType(tb.yun(), false);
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
            w.getBlockAt(bx, ay, bz).setType(tp.kutuk(), false);
            w.getBlockAt(bx, ay + 1, bz).setType(tp.cit(), false);
            w.getBlockAt(bx, ay + 2, bz).setType(tb.bayrak(), false);
        }
    }
}
