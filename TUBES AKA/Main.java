import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.*;
import javax.imageio.ImageIO;

public class Main {

    // ================= PERTUMBUHAN POPULASI ITERATIF =================
    // P(n) = P0 * (1 + r)^n
    static long populasiIteratif(long awal, double rate, int tahun) {
        long pop = awal;
        for (int i = 0; i < tahun; i++) {
            pop += (long)(pop * rate);
        }
        return pop;
    }

    // ================= PERTUMBUHAN POPULASI REKURSIF =================
    static long populasiRekursif(long awal, double rate, int tahun) {
        if (tahun == 0) return awal;
        long prev = populasiRekursif(awal, rate, tahun - 1);
        return prev + (long)(prev * rate);
    }

    // ================= GRAFIK PNG =================
    static void grafikPerformance(int[] n, long[] it, long[] rek) {

        int w = 1100, h = 700;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Background
        g.setColor(new Color(245, 248, 252));
        g.fillRect(0, 0, w, h);

        // Judul
        g.setFont(new Font("Arial", Font.BOLD, 30));
        g.setColor(Color.BLACK);
        g.drawString("Perbandingan Iteratif vs Rekursif", 260, 50);

        g.setFont(new Font("Arial", Font.PLAIN, 18));
        g.drawString("Simulasi Pertumbuhan Populasi Hiu", 350, 85);

        // Area grafik
        int x0 = 120, y0 = 560;
        int xMax = 950, yMax = 140;

        // Axis
        g.drawLine(x0, y0, xMax, y0);
        g.drawLine(x0, y0, x0, yMax);

        // Cari nilai maksimum
        long max = 0;
        for (long v : it) max = Math.max(max, v);
        for (long v : rek) max = Math.max(max, v);

        int stepX = (xMax - x0) / (n.length - 1);

        // Grid Y
        g.setFont(new Font("Arial", Font.PLAIN, 12));
        for (int i = 0; i <= 5; i++) {
            int y = y0 - i * 80;
            g.setColor(new Color(200, 200, 200));
            g.drawLine(x0, y, xMax, y);
            g.setColor(Color.BLACK);
            g.drawString((max * i / 5) + " µs", 40, y + 5);
        }

        // ===== ITERATIF (BIRU) =====
        g.setColor(Color.BLUE);
        g.setStroke(new BasicStroke(3));

        for (int i = 1; i < n.length; i++) {
            int x1 = x0 + (i - 1) * stepX;
            int y1 = y0 - (int)(it[i - 1] * 420.0 / max);
            int x2 = x0 + i * stepX;
            int y2 = y0 - (int)(it[i] * 420.0 / max);

            g.drawLine(x1, y1, x2, y2);
            g.fillOval(x2 - 4, y2 - 4, 8, 8);
            g.drawString(it[i] + " µs", x2 - 28, y2 - 12);
        }

        // ===== REKURSIF (MERAH) =====
        g.setColor(Color.RED);

        for (int i = 1; i < n.length; i++) {
            int x1 = x0 + (i - 1) * stepX;
            int y1 = y0 - (int)(rek[i - 1] * 420.0 / max);
            int x2 = x0 + i * stepX;
            int y2 = y0 - (int)(rek[i] * 420.0 / max);

            g.drawLine(x1, y1, x2, y2);
            g.fillOval(x2 - 4, y2 - 4, 8, 8);
            g.drawString(rek[i] + " µs", x2 - 28, y2 + 18);
        }

        // Label X
        g.setColor(Color.BLACK);
        g.setFont(new Font("Arial", Font.PLAIN, 14));
        for (int i = 0; i < n.length; i++) {
            g.drawString("Tahun=" + n[i], x0 + i * stepX - 25, y0 + 30);
        }

        // Legend
        g.setFont(new Font("Arial", Font.BOLD, 14));
        g.setColor(Color.BLUE);
        g.fillRect(740, 120, 18, 10);
        g.setColor(Color.BLACK);
        g.drawString("Iteratif", 765, 130);

        g.setColor(Color.RED);
        g.fillRect(740, 150, 18, 10);
        g.drawString("Rekursif", 765, 160);

        try {
            File f = new File("grafik_populasi_hiu.png");
            ImageIO.write(img, "png", f);
            Desktop.getDesktop().open(f);
        } catch (IOException e) {
            System.out.println("Gagal membuat grafik");
        }
    }

    // ================= MAIN =================
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        ArrayList<Integer> nList = new ArrayList<>();
        ArrayList<Long> itList = new ArrayList<>();
        ArrayList<Long> rekList = new ArrayList<>();

        long populasiAwal = 1000;      // populasi awal hiu
        double growthRate = 0.05;      // 5% per tahun

        System.out.println("========================================================");
        System.out.println(" SIMULASI PERTUMBUHAN POPULASI HIU DI LAUTAN");
        System.out.println(" Analisis Algoritma Iteratif vs Rekursif");
        System.out.println(" Populasi Awal : " + populasiAwal + " ekor");
        System.out.println(" Laju Pertumbuhan : 5% per tahun");
        System.out.println(" Input 0 untuk selesai");
        System.out.println("========================================================");

        while (true) {
            System.out.print("Masukkan jumlah tahun simulasi: ");
            int tahun = sc.nextInt();
            if (tahun == 0) break;

            long s1 = System.nanoTime();
            populasiIteratif(populasiAwal, growthRate, tahun);
            long e1 = System.nanoTime();

            long s2 = System.nanoTime();
            populasiRekursif(populasiAwal, growthRate, tahun);
            long e2 = System.nanoTime();

            itList.add((e1 - s1) / 1_000);   // microsecond
            rekList.add((e2 - s2) / 1_000);
            nList.add(tahun);

            System.out.println("✔ Simulasi " + tahun + " tahun selesai\n");
        }

        // ===== TABEL HASIL =====
        System.out.println("\n+--------+------------------+------------------+");
        System.out.printf("| %-6s | %-16s | %-16s |\n",
                "Tahun", "Recursive (µs)", "Iterative (µs)");
        System.out.println("+--------+------------------+------------------+");

        for (int i = 0; i < nList.size(); i++) {
            System.out.printf("| %-6d | %16d | %16d |\n",
                    nList.get(i),
                    rekList.get(i),
                    itList.get(i));
        }

        System.out.println("+--------+------------------+------------------+");

        grafikPerformance(
                nList.stream().mapToInt(i -> i).toArray(),
                itList.stream().mapToLong(i -> i).toArray(),
                rekList.stream().mapToLong(i -> i).toArray()
        );

        System.out.println("\nGrafik berhasil dibuat: grafik_populasi_hiu.png");
        System.out.println("Kompleksitas Teoritis: Iteratif O(n), Rekursif O(n)");
    }
}
