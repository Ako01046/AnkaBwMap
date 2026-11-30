package tr.anka;

import org.bukkit.*;
import org.bukkit.block.*;
import org.bukkit.block.data.type.Bed;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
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
        else if (a.size() == 2) liste.addAll(List.of("lighthouse", "col", "buz"));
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
            p.sendMessage(prf + "§e/bwolustur <arena_adi> [lighthouse|col|buz] §7- Hypixel tarzinda tam BedWars haritasi insa eder!");
            return true;
        }

        String arenaAdi = a.get(0).toLowerCase();
        String tema = a.size() >= 2 ? a.get(1).toLowerCase() : "lighthouse";
        Location merkez = p.getLocation().getBlock().getLocation();
        merkez.setY(80);

        p.sendMessage(prf + "§e" + arenaAdi + " §aharitası Hypixel mimarisiyle insa ediliyor...");
        haritayiInsaEt(p, merkez, arenaAdi, tema);
        p.sendMessage(prf + "§a§lTAMAMLANDI! §e/bw katil " + arenaAdi + " §ayazarak hemen oynayabilirsin!");
        return true;
    }

    private void adaAltiSarkit(World w, int cx, int cy, int cz, int yaricap, int derinlik) {
        Random r = new Random(cx * 31L + cz);
        for (int y = 0; y < derinlik; y++) {
            double oran = 1.0 - ((double) y / derinlik);
            int rKat = (int) Math.ceil(yaricap * oran);
            for (int x = -rKat; x <= rKat; x++) {
                for (int z = -rKat; z <= rKat; z++) {
                    double d = Math.sqrt(x * x + z * z) + (r.nextDouble() * 1.4 - 0.7);
                    if (d <= yaricap * oran) {
                        Material m = r.nextInt(3) == 0 ? Material.ANDESITE : (r.nextInt(2) == 0 ? Material.STONE : Material.COBBLESTONE);
                        w.getBlockAt(cx + x, cy - 2 - y, cz + z).setType(m);
                    }
                }
            }
        }
    }

    private void haritayiInsaEt(Player p, Location m, String arenaAdi, String tema) {
        World w = m.getWorld();
        int mx = m.getBlockX(), my = m.getBlockY(), mz = m.getBlockZ();

        Material anaBlok = tema.equals("col") ? Material.SMOOTH_SANDSTONE : (tema.equals("buz") ? Material.PACKED_ICE : Material.STONE_BRICKS);
        Material susBlok = tema.equals("col") ? Material.CHISELED_SANDSTONE : (tema.equals("buz") ? Material.BLUE_ICE : Material.CHISELED_STONE_BRICKS);
        Material ahsap = tema.equals("col") ? Material.ACACIA_PLANKS : Material.SPRUCE_PLANKS;
        Material kutuk = tema.equals("col") ? Material.STRIPPED_ACACIA_LOG : (tema.equals("buz") ? Material.SPRUCE_LOG : Material.OAK_LOG);
        Material cit = tema.equals("col") ? Material.ACACIA_FENCE : Material.SPRUCE_FENCE;

        p.performCommand("bw olustur " + arenaAdi);

        int ly = my + 36;
        for (int x = -9; x <= 9; x++) {
            for (int z = -9; z <= 9; z++) {
                if (Math.abs(x) <= 8 && Math.abs(z) <= 8) {
                    w.getBlockAt(mx + x, ly - 1, mz + z).setType((x + z) % 2 == 0 ? Material.WHITE_STAINED_GLASS : Material.GRAY_STAINED_GLASS);
                }
                if (Math.abs(x) == 9 || Math.abs(z) == 9) {
                    w.getBlockAt(mx + x, ly - 1, mz + z).setType(Material.QUARTZ_BLOCK);
                    for (int y = 0; y <= 3; y++) w.getBlockAt(mx + x, ly + y, mz + z).setType(y == 3 ? Material.SEA_LANTERN : Material.LIGHT_BLUE_STAINED_GLASS_PANE);
                }
            }
        }
        p.teleport(new Location(w, mx + 0.5, ly + 1, mz + 0.5));
        p.performCommand("bw lobi " + arenaAdi);

        adaAltiSarkit(w, mx, my, mz, 14, 18);
        for (int x = -14; x <= 14; x++) {
            for (int z = -14; z <= 14; z++) {
                double dist = Math.sqrt(x * x + z * z);
                if (dist <= 14.2) {
                    w.getBlockAt(mx + x, my - 1, mz + z).setType(dist < 5 ? susBlok : (dist > 11.5 ? ahsap : anaBlok));
                    if (dist >= 13.2 && (x + z) % 2 == 0) {
                        w.getBlockAt(mx + x, my, mz + z).setType(anaBlok);
                        w.getBlockAt(mx + x, my + 1, mz + z).setType(cit);
                        if ((x + z) % 4 == 0) w.getBlockAt(mx + x, my + 2, mz + z).setType(Material.LANTERN);
                    }
                }
            }
        }

        List<int[]> kuleAyak = List.of(new int[]{3, 3}, new int[]{-3, 3}, new int[]{3, -3}, new int[]{-3, -3});
        for (int[] ka : kuleAyak) {
            int kx = Array.getInt(ka, 0);
            int kz = Array.getInt(ka, 1);
            for (int y = 0; y <= 9; y++) w.getBlockAt(mx + kx, my + y, mz + kz).setType(kutuk);
        }
        for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {
                w.getBlockAt(mx + x, my + 6, mz + z).setType(ahsap);
                if (Math.abs(x) <= 3 && Math.abs(z) <= 3) w.getBlockAt(mx + x, my + 10, mz + z).setType(anaBlok);
                if (Math.abs(x) <= 1 && Math.abs(z) <= 1) w.getBlockAt(mx + x, my + 11, mz + z).setType(Material.RED_TERRACOTTA);
            }
        }
        w.getBlockAt(mx, my + 12, mz).setType(Material.BEACON);

        List<int[]> zumrutNoktalar = List.of(new int[]{7, 7}, new int[]{-7, 7}, new int[]{7, -7}, new int[]{-7, -7});
        for (int[] zn : zumrutNoktalar) {
            int zx = Array.getInt(zn, 0);
            int zz = Array.getInt(zn, 1);
            w.getBlockAt(mx + zx, my - 1, mz + zz).setType(Material.EMERALD_BLOCK);
            w.getBlockAt(mx + zx, my, mz + zz).setType(Material.SMOOTH_STONE_SLAB);
            p.teleport(new Location(w, mx + zx + 0.5, my + 1, mz + zz + 0.5));
            p.performCommand("bw jenerator " + arenaAdi + " zumrut");
        }
        p.teleport(new Location(w, mx + 0.5, my + 14, mz + 0.5));
        p.performCommand("bw izleyici " + arenaAdi);
        List<int[]> elmasAdalar = List.of(new int[]{34, 34}, new int[]{-34, 34}, new int[]{34, -34}, new int[]{-34, -34});
        for (int[] ea : elmasAdalar) {
            int ex = mx + Array.getInt(ea, 0);
            int ez = mz + Array.getInt(ea, 1);
            adaAltiSarkit(w, ex, my, ez, 6, 10);
            for (int x = -5; x <= 5; x++) {
                for (int z = -5; z <= 5; z++) {
                    int mDist = Math.abs(x) + Math.abs(z);
                    if (mDist <= 7) {
                        w.getBlockAt(ex + x, my - 1, ez + z).setType(mDist <= 2 ? susBlok : anaBlok);
                        if (mDist <= 2) w.getBlockAt(ex + x, my, ez + z).setType(ahsap);
                    }
                }
            }
            w.getBlockAt(ex, my, ez).setType(Material.DIAMOND_BLOCK);
            List<int[]> sutun = List.of(new int[]{2, 2}, new int[]{-2, 2}, new int[]{2, -2}, new int[]{-2, -2});
            for (int[] s : sutun) {
                int sx = Array.getInt(s, 0);
                int sz = Array.getInt(s, 1);
                for (int y = 1; y <= 4; y++) w.getBlockAt(ex + sx, my + y, ez + sz).setType(kutuk);
            }
            for (int x = -2; x <= 2; x++) {
                for (int z = -2; z <= 2; z++) w.getBlockAt(ex + x, my + 5, ez + z).setType(anaBlok);
            }
            w.getBlockAt(ex, my + 6, ez).setType(Material.SEA_LANTERN);
            p.teleport(new Location(w, ex + 0.5, my + 1, ez + 0.5));
            p.performCommand("bw jenerator " + arenaAdi + " elmas");
        }

        takimAdasiInsa(p, w, mx, my, mz - 54, arenaAdi, "kirmizi", Material.RED_WOOL, Material.RED_TERRACOTTA, Material.RED_BED, Material.RED_BANNER, BlockFace.SOUTH, anaBlok, ahsap, kutuk, cit);
        takimAdasiInsa(p, w, mx, my, mz + 54, arenaAdi, "mavi", Material.BLUE_WOOL, Material.BLUE_TERRACOTTA, Material.BLUE_BED, Material.BLUE_BANNER, BlockFace.NORTH, anaBlok, ahsap, kutuk, cit);
        takimAdasiInsa(p, w, mx + 54, my, mz, arenaAdi, "yesil", Material.GREEN_WOOL, Material.GREEN_TERRACOTTA, Material.GREEN_BED, Material.GREEN_BANNER, BlockFace.WEST, anaBlok, ahsap, kutuk, cit);
        takimAdasiInsa(p, w, mx - 54, my, mz, arenaAdi, "sari", Material.YELLOW_WOOL, Material.YELLOW_TERRACOTTA, Material.YELLOW_BED, Material.YELLOW_BANNER, BlockFace.EAST, anaBlok, ahsap, kutuk, cit);

        p.teleport(new Location(w, mx + 0.5, ly + 1, mz + 0.5));
    }

    private void takimAdasiInsa(Player p, World w, int ax, int ay, int az, String arena, String takim,
                                Material yun, Material kil, Material yatakMat, Material bayrak,
                                BlockFace yon, Material anaBlok, Material ahsap, Material kutuk, Material cit) {
        int dx = yon.getModX();
        int dz = yon.getModZ();
        int rx = -dz;
        int rz = dx;

        adaAltiSarkit(w, ax, ay, az, 9, 14);

        for (int ileri = -8; ileri <= 8; ileri++) {
            for (int yan = -7; yan <= 7; yan++) {
                if (Math.abs(ileri) == 8 && Math.abs(yan) >= 6) continue;
                int bx = ax + dx * ileri + rx * yan;
                int bz = az + dz * ileri + rz * yan;
                boolean kenar = (Math.abs(ileri) == 8 || Math.abs(yan) == 7);
                w.getBlockAt(bx, ay - 1, bz).setType(kenar ? anaBlok : ((ileri + yan) % 2 == 0 ? ahsap : kil));
            }
        }

        for (int ileri = -8; ileri <= -3; ileri++) {
            for (int yan = -6; yan <= 6; yan++) {
                int bx = ax + dx * ileri + rx * yan;
                int bz = az + dz * ileri + rz * yan;
                boolean duvar = (ileri == -8 || Math.abs(yan) == 6);
                if (duvar) {
                    for (int y = 0; y <= 4; y++) {
                        Material m = (Math.abs(yan) == 6 && (ileri == -8 || ileri == -3)) ? kutuk : (y == 2 ? yun : anaBlok);
                        w.getBlockAt(bx, ay + y, bz).setType(m);
                    }
                }
                w.getBlockAt(bx, ay + 5, bz).setType(ahsap);
                if (ileri == -3 && Math.abs(yan) < 6) {
                    w.getBlockAt(bx, ay + 6, bz).setType(cit);
                }
                int catiYuk = 6 + (6 - Math.abs(yan)) / 2;
                if (ileri <= -5) {
                    w.getBlockAt(bx, ay + catiYuk, bz).setType(Math.abs(yan) % 2 == 0 ? kil : yun);
                }
            }
        }

        for (int yan : List.of(-7, 7)) {
            int bx = ax + dx * 7 + rx * yan;
            int bz = az + dz * 7 + rz * yan;
            w.getBlockAt(bx, ay, bz).setType(kutuk);
            w.getBlockAt(bx, ay + 1, bz).setType(cit);
            w.getBlockAt(bx, ay + 2, bz).setType(bayrak);
        }

        int jx = ax - dx * 6;
        int jz = az - dz * 6;
        w.getBlockAt(jx, ay - 1, jz).setType(Material.IRON_BLOCK);
        w.getBlockAt(jx, ay, jz).setType(Material.BLAST_FURNACE);
        w.getBlockAt(jx, ay + 3, jz).setType(Material.LANTERN);
        p.teleport(new Location(w, jx + 0.5, ay + 1, jz + 0.5));
        p.performCommand("bw jenerator " + arena + " demir");
        p.performCommand("bw jenerator " + arena + " altin");

        Location dogusLoc = new Location(w, ax - dx * 2 + 0.5, ay, az - dz * 2 + 0.5);
        dogusLoc.setDirection(new org.bukkit.util.Vector(dx, 0, dz));
        p.teleport(dogusLoc);
        p.performCommand("bw takim " + arena + " " + takim + " dogus");

        int yx = ax + dx * 4;
        int yz = az + dz * 4;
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

        int sagX = ax + dx * 1 + rx * 5;
        int sagZ = az + dz * 1 + rz * 5;
        w.getBlockAt(sagX + rx, ay, sagZ + rz).setType(anaBlok);
        w.getBlockAt(sagX + rx, ay + 1, sagZ + rz).setType(yun);
        w.getBlockAt(sagX + rx, ay + 2, sagZ + rz).setType(Material.LANTERN);
        Location marketLoc = new Location(w, sagX + 0.5, ay, sagZ + 0.5);
        marketLoc.setDirection(new org.bukkit.util.Vector(-rx, 0, -rz));
        p.teleport(marketLoc);
        p.performCommand("bw marketkoy");

        int solX = ax + dx * 1 - rx * 5;
        int solZ = az + dz * 1 - rz * 5;
        w.getBlockAt(solX - rx, ay, solZ - rz).setType(anaBlok);
        w.getBlockAt(solX - rx, ay + 1, solZ - rz).setType(yun);
        w.getBlockAt(solX - rx, ay + 2, solZ - rz).setType(Material.LANTERN);
        Location yuksLoc = new Location(w, solX + 0.5, ay, solZ + 0.5);
        yuksLoc.setDirection(new org.bukkit.util.Vector(rx, 0, rz));
        p.teleport(yuksLoc);
        p.performCommand("bw yukseltmekoy");
    }
}
