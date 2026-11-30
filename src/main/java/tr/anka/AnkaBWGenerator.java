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
        if (a.size() == 1) liste.addAll(List.of("solo1", "solo2", "duo1", "arena1"));
        else if (a.size() == 2) liste.addAll(List.of("hypixel", "col", "buz"));
        String son = a.get(a.size() - 1).toLowerCase();
        return liste.stream().filter(s -> s.startsWith(son)).toList();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String... args) {
        if (!(sender instanceof Player p)) return true;
        String prf = "§8[§6AnkaBWGen§8] ";
        if (!p.isOp()) { p.sendMessage(prf + "§cYetkin yok!"); return true; }

        List<String> a = Arrays.asList(args);
        if (a.isEmpty()) {
            p.sendMessage(prf + "§e/bwolustur <arena_adi> [hypixel|col|buz] §7- Profesyonel Hypixel BedWars haritasi insa eder!");
            return true;
        }

        String arenaAdi = a.get(0).toLowerCase();
        String tema = a.size() >= 2 ? a.get(1).toLowerCase() : "hypixel";
        Location merkez = p.getLocation().getBlock().getLocation();
        merkez.setY(80);

        p.sendMessage(prf + "§e" + arenaAdi + " §aharitası tam Hypixel mimarisiyle insa ediliyor...");
        haritayiInsaEt(p, merkez, arenaAdi, tema);
        p.sendMessage(prf + "§a§lHARITA HAZIR! §e/bw katil " + arenaAdi + " §ayazarak oynayabilirsin!");
        return true;
    }

    private void adaAltiKaya(World w, int cx, int cy, int cz, int yaricap, int derinlik) {
        Random r = new Random(cx * 37L + cz * 13L);
        for (int y = 0; y < derinlik; y++) {
            double oran = Math.pow(1.0 - ((double) y / derinlik), 0.75);
            int rKat = (int) Math.ceil(yaricap * oran);
            for (int x = -rKat; x <= rKat; x++) {
                for (int z = -rKat; z <= rKat; z++) {
                    double gurultu = (r.nextDouble() * 1.8) - 0.9;
                    if (Math.sqrt(x * x + z * z) + gurultu <= yaricap * oran) {
                        Material m = (y < 2) ? Material.STONE_BRICKS : (r.nextInt(3) == 0 ? Material.ANDESITE : (r.nextInt(2) == 0 ? Material.STONE : Material.COBBLESTONE));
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

    private void haritayiInsaEt(Player p, Location m, String arenaAdi, String tema) {
        World w = m.getWorld();
        int mx = m.getBlockX(), my = m.getBlockY(), mz = m.getBlockZ();

        Material anaBlok = tema.equals("col") ? Material.SMOOTH_SANDSTONE : (tema.equals("buz") ? Material.PACKED_ICE : Material.STONE_BRICKS);
        Material susBlok = tema.equals("col") ? Material.CHISELED_SANDSTONE : (tema.equals("buz") ? Material.BLUE_ICE : Material.CHISELED_STONE_BRICKS);
        Material ahsap = tema.equals("col") ? Material.ACACIA_PLANKS : Material.SPRUCE_PLANKS;
        Material kutuk = tema.equals("col") ? Material.STRIPPED_ACACIA_LOG : (tema.equals("buz") ? Material.SPRUCE_LOG : Material.DARK_OAK_LOG);
        Material merdiven = tema.equals("col") ? Material.SANDSTONE_STAIRS : (tema.equals("buz") ? Material.SPRUCE_STAIRS : Material.STONE_BRICK_STAIRS);
        Material cit = tema.equals("col") ? Material.ACACIA_FENCE : Material.SPRUCE_FENCE;

        p.performCommand("bw olustur " + arenaAdi);

        // 1. Hypixel Tarzi Cam Bekleme Lobisi (Yukarida Y+42)
        int ly = my + 42;
        for (int x = -10; x <= 10; x++) {
            for (int z = -10; z <= 10; z++) {
                boolean kenar = (Math.abs(x) == 10 || Math.abs(z) == 10);
                w.getBlockAt(mx + x, ly - 1, mz + z).setType(kenar ? Material.QUARTZ_BLOCK : ((x + z) % 2 == 0 ? Material.WHITE_STAINED_GLASS : Material.LIGHT_GRAY_STAINED_GLASS));
                if (kenar) {
                    for (int y = 0; y <= 3; y++) {
                        w.getBlockAt(mx + x, ly + y, mz + z).setType(y == 3 ? Material.SEA_LANTERN : Material.WHITE_STAINED_GLASS_PANE);
                    }
                }
            }
        }
        p.teleport(new Location(w, mx + 0.5, ly + 1, mz + 0.5));
        p.performCommand("bw lobi " + arenaAdi);

        // 2. Devasa Cift Katli Hypixel Merkez Adasi (Mid - Yaricap 18)
        adaAltiKaya(w, mx, my, mz, 18, 24);
        for (int x = -18; x <= 18; x++) {
            for (int z = -18; z <= 18; z++) {
                double dist = Math.sqrt(x * x + z * z);
                if (dist <= 18.2) {
                    Material zemin = dist < 6 ? susBlok : (dist > 15 ? ahsap : ((x + z) % 3 == 0 ? Material.ANDESITE : anaBlok));
                    w.getBlockAt(mx + x, my - 1, mz + z).setType(zemin);
                    if (dist >= 17.2 && (x + z) % 2 == 0) {
                        w.getBlockAt(mx + x, my, mz + z).setType(anaBlok);
                        w.getBlockAt(mx + x, my + 1, mz + z).setType(cit);
                        if ((x + z) % 4 == 0) w.getBlockAt(mx + x, my + 2, mz + z).setType(Material.LANTERN);
                    }
                }
            }
        }
        // Orta Ada Merkez Saat Kulesi ve Kemerli Kopru Cati
        List<int[]> kuleSutun = List.of(new int[]{4, 4}, new int[]{-4, 4}, new int[]{4, -4}, new int[]{-4, -4});
        for (int[] ks : kuleSutun) {
            int kx = Array.getInt(ks, 0), kz = Array.getInt(ks, 1);
            for (int y = 0; y <= 12; y++) w.getBlockAt(mx + kx, my + y, mz + kz).setType(kutuk);
        }
        for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {
                w.getBlockAt(mx + x, my + 7, mz + z).setType(ahsap);
                if (Math.abs(x) <= 4 && Math.abs(z) <= 4) w.getBlockAt(mx + x, my + 13, mz + z).setType(anaBlok);
                if (Math.abs(x) <= 2 && Math.abs(z) <= 2) w.getBlockAt(mx + x, my + 14, mz + z).setType(Material.RED_TERRACOTTA);
            }
        }
        w.getBlockAt(mx, my + 15, mz).setType(Material.BEACON);

        // 4 Merdivenli Zumrut Sunagi (Mid'in 4 kosesinde ozel havuz)
        List<int[]> zumrutNoktalar = List.of(new int[]{10, 10}, new int[]{-10, 10}, new int[]{10, -10}, new int[]{-10, -10});
        for (int[] zn : zumrutNoktalar) {
            int zx = mx + Array.getInt(zn, 0), zz = mz + Array.getInt(zn, 1);
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    w.getBlockAt(zx + dx, my - 1, zz + dz).setType((dx == 0 && dz == 0) ? Material.EMERALD_BLOCK : susBlok);
                    if (Math.abs(dx) == 1 && Math.abs(dz) == 1) {
                        w.getBlockAt(zx + dx, my, zz + dz).setType(cit);
                        w.getBlockAt(zx + dx, my + 1, zz + dz).setType(Material.LANTERN);
                    }
                }
            }
            p.teleport(new Location(w, zx + 0.5, my, zz + 0.5));
            p.performCommand("bw jenerator " + arenaAdi + " zumrut");
        }
        p.teleport(new Location(w, mx + 0.5, my + 17, mz + 0.5));
        p.performCommand("bw izleyici " + arenaAdi);
        // 3. 4 Hypixel Elmas Tapinagi (Capraz Koselerde 42 Blok Mesafede)
        List<int[]> elmasAdalar = List.of(new int[]{42, 42}, new int[]{-42, 42}, new int[]{42, -42}, new int[]{-42, -42});
        for (int[] ea : elmasAdalar) {
            int ex = mx + Array.getInt(ea, 0), ez = mz + Array.getInt(ea, 1);
            adaAltiKaya(w, ex, my, ez, 7, 13);
            for (int x = -6; x <= 6; x++) {
                for (int z = -6; z <= 6; z++) {
                    int mDist = Math.abs(x) + Math.abs(z);
                    if (mDist <= 8) {
                        w.getBlockAt(ex + x, my - 1, ez + z).setType(mDist <= 3 ? susBlok : anaBlok);
                        if (mDist <= 2) w.getBlockAt(ex + x, my, ez + z).setType(ahsap);
                    }
                }
            }
            w.getBlockAt(ex, my, ez).setType(Material.DIAMOND_BLOCK);
            List<int[]> sutun = List.of(new int[]{3, 3}, new int[]{-3, 3}, new int[]{3, -3}, new int[]{-3, -3});
            for (int[] s : sutun) {
                int sx = Array.getInt(s, 0), sz = Array.getInt(s, 1);
                for (int y = 1; y <= 5; y++) w.getBlockAt(ex + sx, my + y, ez + sz).setType(kutuk);
            }
            for (int x = -3; x <= 3; x++) {
                for (int z = -3; z <= 3; z++) w.getBlockAt(ex + x, my + 6, ez + z).setType(anaBlok);
            }
            w.getBlockAt(ex, my + 7, ez).setType(Material.SEA_LANTERN);
            p.teleport(new Location(w, ex + 0.5, my + 1, ez + 0.5));
            p.performCommand("bw jenerator " + arenaAdi + " elmas");
        }

        // 4. 4 Tam Donanimli Hypixel Takim Adasi (Merkezden 64 Blok Mesafede)
        takimAdasiInsa(p, w, mx, my, mz - 64, arenaAdi, "kirmizi", Material.RED_WOOL, Material.RED_TERRACOTTA, Material.RED_BED, Material.RED_BANNER, BlockFace.SOUTH, anaBlok, susBlok, ahsap, kutuk, merdiven, cit);
        takimAdasiInsa(p, w, mx, my, mz + 64, arenaAdi, "mavi", Material.BLUE_WOOL, Material.BLUE_TERRACOTTA, Material.BLUE_BED, Material.BLUE_BANNER, BlockFace.NORTH, anaBlok, susBlok, ahsap, kutuk, merdiven, cit);
        takimAdasiInsa(p, w, mx + 64, my, mz, arenaAdi, "yesil", Material.GREEN_WOOL, Material.GREEN_TERRACOTTA, Material.GREEN_BED, Material.GREEN_BANNER, BlockFace.WEST, anaBlok, susBlok, ahsap, kutuk, merdiven, cit);
        takimAdasiInsa(p, w, mx - 64, my, mz, arenaAdi, "sari", Material.YELLOW_WOOL, Material.YELLOW_TERRACOTTA, Material.YELLOW_BED, Material.YELLOW_BANNER, BlockFace.EAST, anaBlok, susBlok, ahsap, kutuk, merdiven, cit);

        p.teleport(new Location(w, mx + 0.5, ly + 1, mz + 0.5));
    }

    private void takimAdasiInsa(Player p, World w, int ax, int ay, int az, String arena, String takim,
                                Material yun, Material kil, Material yatakMat, Material bayrak,
                                BlockFace yon, Material anaBlok, Material susBlok, Material ahsap, Material kutuk, Material merdiven, Material cit) {
        int dx = yon.getModX();
        int dz = yon.getModZ();
        int rx = -dz;
        int rz = dx;

        adaAltiKaya(w, ax, ay, az, 11, 18);

        // Genis Ada Zemini (On-Arka: -10..+10, Sag-Sol: -8..+8)
        for (int ileri = -10; ileri <= 10; ileri++) {
            for (int yan = -8; yan <= 8; yan++) {
                if (Math.abs(ileri) >= 9 && Math.abs(yan) >= 7) continue;
                int bx = ax + dx * ileri + rx * yan;
                int bz = az + dz * ileri + rz * yan;
                boolean disCerceve = (Math.abs(ileri) == 10 || Math.abs(yan) == 8);
                w.getBlockAt(bx, ay - 1, bz).setType(disCerceve ? anaBlok : ((ileri + yan) % 2 == 0 ? ahsap : susBlok));
            }
        }

        // Arka Base Binasi (Forge Holu + Ust Teras + Sivri Cati)
        for (int ileri = -10; ileri <= -3; ileri++) {
            for (int yan = -7; yan <= 7; yan++) {
                int bx = ax + dx * ileri + rx * yan;
                int bz = az + dz * ileri + rz * yan;
                boolean arkaDuvar = (ileri == -10);
                boolean yanDuvar = (Math.abs(yan) == 7);
                boolean onSutun = (ileri == -3 && (Math.abs(yan) == 7 || Math.abs(yan) == 3));

                if (arkaDuvar || yanDuvar || onSutun) {
                    for (int y = 0; y <= 4; y++) {
                        Material m = (yanDuvar && (ileri == -10 || ileri == -3)) ? kutuk : (y == 2 ? kil : anaBlok);
                        w.getBlockAt(bx, ay + y, bz).setType(m);
                    }
                }
                // 2. Kat Ust Teras & Korkuluk
                w.getBlockAt(bx, ay + 5, bz).setType(ahsap);
                if (ileri == -3 && Math.abs(yan) < 7) w.getBlockAt(bx, ay + 6, bz).setType(cit);

                // Sivri Ucgen Hypixel Catisi
                int catiYuk = 6 + (7 - Math.abs(yan)) / 2;
                if (ileri <= -5) {
                    w.getBlockAt(bx, ay + catiYuk, bz).setType(Math.abs(yan) % 2 == 0 ? kil : yun);
                }
            }
        }

        // Ust Terasa Cikan Gercek Merdivenler (Sol ve Sag Icte)
        for (int basamak = 0; basamak < 6; basamak++) {
            int my = ay + basamak;
            int mi = -8 + basamak;
            merdivenKoy(w, ax + dx * mi + rx * 6, my, az + dz * mi + rz * 6, merdiven, yon);
            merdivenKoy(w, ax + dx * mi - rx * 6, my, az + dz * mi - rz * 6, merdiven, yon);
        }

        // 1. FORGE OCAGI (En arkada ozel havuz icinde - esyalar etrafa sacilmaz)
        int fx = ax - dx * 8;
        int fz = az - dz * 8;
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                int px = fx + dx * i + rx * j;
                int pz = fz + dz * i + rz * j;
                w.getBlockAt(px, ay - 1, pz).setType((i == 0 && j == 0) ? Material.IRON_BLOCK : Material.POLISHED_ANDESITE);
                if (Math.abs(i) == 1 || Math.abs(j) == 1) {
                    w.getBlockAt(px, ay, pz).setType(Material.SMOOTH_STONE_SLAB);
                }
            }
        }
        w.getBlockAt(fx, ay + 3, fz).setType(Material.IRON_BARS);
        w.getBlockAt(fx, ay + 4, fz).setType(Material.LANTERN);
        p.teleport(new Location(w, fx + 0.5, ay + 0.5, fz + 0.5));
        p.performCommand("bw jenerator " + arena + " demir");
        p.performCommand("bw jenerator " + arena + " altin");

        // 2. OYUNCU DOGUS NOKTASI (Ocagin 4 blok onunde temiz merkezde)
        Location dogusLoc = new Location(w, ax - dx * 4 + 0.5, ay, az - dz * 4 + 0.5);
        dogusLoc.setDirection(new Vector(dx, 0, dz));
        p.teleport(dogusLoc);
        p.performCommand("bw takim " + arena + " " + takim + " dogus");

        // 3. KOYLULER ICIN KEMERLI DUKKAN NISLERI (Orta meydanin sag ve sol duvarinda)
        int sagX = ax + dx * 1 + rx * 6;
        int sagZ = az + dz * 1 + rz * 6;
        w.getBlockAt(sagX + rx, ay, sagZ + rz).setType(anaBlok);
        w.getBlockAt(sagX + rx, ay + 1, sagZ + rz).setType(yun);
        w.getBlockAt(sagX + rx, ay + 2, sagZ + rz).setType(anaBlok);
        w.getBlockAt(sagX, ay + 2, sagZ).setType(Material.LANTERN);
        Location marketLoc = new Location(w, sagX + 0.5, ay, sagZ + 0.5);
        marketLoc.setDirection(new Vector(-rx, 0, -rz));
        p.teleport(marketLoc);
        p.performCommand("bw marketkoy");

        int solX = ax + dx * 1 - rx * 6;
        int solZ = az + dz * 1 - rz * 6;
        w.getBlockAt(solX - rx, ay, solZ - rz).setType(anaBlok);
        w.getBlockAt(solX - rx, ay + 1, solZ - rz).setType(yun);
        w.getBlockAt(solX - rx, ay + 2, solZ - rz).setType(anaBlok);
        w.getBlockAt(solX, ay + 2, solZ).setType(Material.LANTERN);
        Location yuksLoc = new Location(w, solX + 0.5, ay, solZ + 0.5);
        yuksLoc.setDirection(new Vector(rx, 0, rz));
        p.teleport(yuksLoc);
        p.performCommand("bw yukseltmekoy");

        // 4. ON MEYDANDA HYPIXEL YATAK PLATFORMU (Ileri +6)
        int yx = ax + dx * 6;
        int yz = az + dz * 6;
        for (int i = -1; i <= 2; i++) {
            for (int j = -1; j <= 1; j++) {
                w.getBlockAt(yx + dx * i + rx * j, ay - 1, yz + dz * i + rz * j).setType(yun);
            }
        }
        Block ayak = w.getBlockAt(yx, ay, yz);
        Block bas = w.getBlockAt(yx + dx, ay, yz + dz);
        ayak.setType(yatakMat, false);
        bas.setType(yatakMat, false);
        if (ayak.getBlockData() instanceof Bed bAyak && bas.getBlockData() instanceof Bed bBas) {
            bAyak.setPart(Bed.Part.FOOT);
            bAyak.setFacing(yon);
            ayak.setBlockData(bAyak, false);
            bBas.setPart(Bed.Part.HEAD);
            bBas.setFacing(yon);
            bas.setBlockData(bBas, false);
        }
        p.teleport(new Location(w, yx + 0.5, ay, yz + 0.5));
        p.performCommand("bw takim " + arena + " " + takim + " yatak");

        // On Kose Takim Bayraklari
        for (int yan : List.of(-8, 8)) {
            int bx = ax + dx * 8 + rx * yan;
            int bz = az + dz * 8 + rz * yan;
            w.getBlockAt(bx, ay, bz).setType(kutuk);
            w.getBlockAt(bx, ay + 1, bz).setType(cit);
            w.getBlockAt(bx, ay + 2, bz).setType(bayrak);
        }
    }
}
