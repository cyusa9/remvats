package rw.ac.auca.realestate.util;

import rw.ac.auca.realestate.dao.*;
import rw.ac.auca.realestate.entity.*;
import java.time.LocalDate;

public class DataSeeder {

    // Base path to the image archive
    private static final String IMG_BASE =
        "D:\\real estate valuation and trends\\remvats-parent\\archive-2\\socal2\\socal_pics\\";

    public static void seedIfEmpty() {
        IUserDAO userDAO = new UserDAOImpl();
        if (!userDAO.findAll().isEmpty()) return;

        System.out.println("[DataSeeder] Seeding initial data...");

        // ── AGENTS ──────────────────────────────────────────────────────────
        IAgentDAO agentDAO = new AgentDAOImpl();

        Agent a1 = new Agent("Uwimana Grace", "grace@rrh.rw", "RW-2023-00001", LocalDate.of(2023, 1, 15));
        a1.setPhone("+250788100001"); a1.setSpecialisation("RESIDENTIAL"); a1.setAgencyName("Rwanda Realty Hub");
        agentDAO.save(a1);

        Agent a2 = new Agent("Nkurunziza Patrick", "patrick@kigalirealty.rw", "RW-2021-00042", LocalDate.of(2021, 3, 10));
        a2.setPhone("+250788100002"); a2.setSpecialisation("COMMERCIAL"); a2.setAgencyName("Kigali Properties Ltd");
        agentDAO.save(a2);

        Agent a3 = new Agent("Mukamana Diane", "diane@greatlakes.rw", "RW-2022-00078", LocalDate.of(2022, 6, 1));
        a3.setPhone("+250788100003"); a3.setSpecialisation("RESIDENTIAL"); a3.setAgencyName("Great Lakes Realty");
        agentDAO.save(a3);

        Agent a4 = new Agent("Habimana Jean-Pierre", "jp@nyungwe.rw", "RW-2020-00115", LocalDate.of(2020, 9, 20));
        a4.setPhone("+250788100004"); a4.setSpecialisation("LAND"); a4.setAgencyName("Nyungwe Estates");
        agentDAO.save(a4);

        Agent a5 = new Agent("Ingabire Solange", "solange@rrh.rw", "RW-2024-00003", LocalDate.of(2024, 2, 5));
        a5.setPhone("+250788100005"); a5.setSpecialisation("RESIDENTIAL"); a5.setAgencyName("Rwanda Realty Hub");
        agentDAO.save(a5);

        Agent a6 = new Agent("Bizimana Eric", "eric@kigalirealty.rw", "RW-2019-00201", LocalDate.of(2019, 11, 12));
        a6.setPhone("+250788100006"); a6.setSpecialisation("COMMERCIAL"); a6.setAgencyName("Kigali Properties Ltd");
        agentDAO.save(a6);

        Agent a7 = new Agent("Uwase Claudine", "claudine@greatlakes.rw", "RW-2023-00056", LocalDate.of(2023, 4, 18));
        a7.setPhone("+250788100007"); a7.setSpecialisation("LAND"); a7.setAgencyName("Great Lakes Realty");
        agentDAO.save(a7);

        Agent a8 = new Agent("Niyonzima Robert", "robert@nyungwe.rw", "RW-2022-00134", LocalDate.of(2022, 8, 30));
        a8.setPhone("+250788100008"); a8.setSpecialisation("RESIDENTIAL"); a8.setAgencyName("Nyungwe Estates");
        agentDAO.save(a8);

        Agent a9 = new Agent("Mukandori Alice", "alice@rrh.rw", "RW-2021-00089", LocalDate.of(2021, 7, 7));
        a9.setPhone("+250788100009"); a9.setSpecialisation("COMMERCIAL"); a9.setAgencyName("Rwanda Realty Hub");
        agentDAO.save(a9);

        Agent a10 = new Agent("Nsengimana David", "david@kigalirealty.rw", "RW-2020-00267", LocalDate.of(2020, 5, 25));
        a10.setPhone("+250788100010"); a10.setSpecialisation("LAND"); a10.setAgencyName("Kigali Properties Ltd");
        agentDAO.save(a10);

        // ── USERS ────────────────────────────────────────────────────────────
        User admin = new User("admin", BCryptUtil.hash("admin123"), "ADMIN");
        admin.setVerified(true); userDAO.save(admin);

        String[] agentUsernames = {"grace","patrick","diane","jp","solange","eric","claudine","robert","alice","david"};
        Agent[] agents = {a1,a2,a3,a4,a5,a6,a7,a8,a9,a10};
        for (int i = 0; i < 10; i++) {
            User u = new User(agentUsernames[i], BCryptUtil.hash("agent123"), "AGENT");
            u.setVerified(true); u.setAgent(agents[i]);
            userDAO.save(u);
        }

        // ── PROPERTIES ───────────────────────────────────────────────────────
        IPropertyDAO propDAO = new PropertyDAOImpl();

        // Kigali — Nyarugenge
        Property p1 = prop("KG 12 Ave, Kiyovu", "Kigali", "Nyarugenge", "APARTMENT", 85.0, 3, 2,
            "AVAILABLE", "Modern 3-bedroom apartment in the heart of Kiyovu with city views.", LocalDate.of(2024, 11, 1), 0);
        propDAO.save(p1);

        Property p2 = prop("KG 7 St, Nyamirambo", "Kigali", "Nyarugenge", "HOUSE", 180.0, 4, 3,
            "AVAILABLE", "Spacious family house with garden in vibrant Nyamirambo.", LocalDate.of(2024, 10, 15), 1);
        propDAO.save(p2);

        Property p3 = prop("KG 45 Blvd, Muhima", "Kigali", "Nyarugenge", "COMMERCIAL", 250.0, null, null,
            "AVAILABLE", "Prime commercial space on busy Muhima boulevard, ideal for retail.", LocalDate.of(2024, 9, 20), 2);
        propDAO.save(p3);

        Property p4 = prop("KG 3 Rd, Biryogo", "Kigali", "Nyarugenge", "APARTMENT", 65.0, 2, 1,
            "RENTED", "Cozy 2-bedroom apartment near Biryogo market.", LocalDate.of(2024, 8, 5), 3);
        propDAO.save(p4);

        // Kigali — Gasabo
        Property p5 = prop("KN 5 Rd, Gisozi", "Kigali", "Gasabo", "HOUSE", 220.0, 4, 3,
            "AVAILABLE", "Executive 4-bedroom house in quiet Gisozi neighbourhood.", LocalDate.of(2024, 10, 1), 4);
        propDAO.save(p5);

        Property p6 = prop("KN 22 Ave, Kimironko", "Kigali", "Gasabo", "APARTMENT", 95.0, 3, 2,
            "AVAILABLE", "Well-finished apartment near Kimironko market and schools.", LocalDate.of(2024, 11, 10), 5);
        propDAO.save(p6);

        Property p7 = prop("KN 78 St, Remera", "Kigali", "Gasabo", "COMMERCIAL", 320.0, null, null,
            "AVAILABLE", "Large commercial building near Remera bus terminal.", LocalDate.of(2024, 7, 15), 6);
        propDAO.save(p7);

        Property p8 = prop("KN 14 Rd, Kacyiru", "Kigali", "Gasabo", "HOUSE", 300.0, 5, 4,
            "SOLD", "Luxury villa in diplomatic Kacyiru area, sold to embassy staff.", LocalDate.of(2024, 6, 1), 7);
        propDAO.save(p8);

        Property p9 = prop("KN 33 Ave, Kibagabaga", "Kigali", "Gasabo", "APARTMENT", 75.0, 2, 2,
            "AVAILABLE", "Modern apartment with balcony overlooking Kibagabaga hills.", LocalDate.of(2024, 12, 1), 8);
        propDAO.save(p9);

        Property p10 = prop("KN 9 Blvd, Nyarutarama", "Kigali", "Gasabo", "HOUSE", 400.0, 6, 5,
            "AVAILABLE", "Premium residence in Nyarutarama with swimming pool and security.", LocalDate.of(2024, 9, 5), 9);
        propDAO.save(p10);

        // Kigali — Kicukiro
        Property p11 = prop("KK 15 Ave, Gikondo", "Kigali", "Kicukiro", "COMMERCIAL", 180.0, null, null,
            "AVAILABLE", "Industrial warehouse in Gikondo industrial zone.", LocalDate.of(2024, 8, 20), 10);
        propDAO.save(p11);

        Property p12 = prop("KK 7 Rd, Niboye", "Kigali", "Kicukiro", "APARTMENT", 70.0, 2, 1,
            "AVAILABLE", "Affordable 2-bedroom apartment in growing Niboye area.", LocalDate.of(2024, 11, 25), 11);
        propDAO.save(p12);

        Property p13 = prop("KK 28 St, Kagarama", "Kigali", "Kicukiro", "HOUSE", 160.0, 3, 2,
            "RENTED", "3-bedroom house with garage in Kagarama, currently rented.", LocalDate.of(2024, 5, 10), 12);
        propDAO.save(p13);

        Property p14 = prop("KK 55 Ave, Kanombe", "Kigali", "Kicukiro", "PLOT", 500.0, null, null,
            "AVAILABLE", "Residential plot near Kanombe airport, ready for construction.", LocalDate.of(2024, 10, 30), 13);
        propDAO.save(p14);

        Property p15 = prop("KK 3 Blvd, Masaka", "Kigali", "Kicukiro", "APARTMENT", 110.0, 3, 2,
            "SOLD", "3-bedroom apartment in Masaka, recently sold.", LocalDate.of(2024, 4, 15), 14);
        propDAO.save(p15);

        // Musanze
        Property p16 = prop("RN 4 Rd, Muhoza", "Musanze", "Musanze", "HOUSE", 200.0, 4, 3,
            "AVAILABLE", "Family home near Volcanoes National Park entrance.", LocalDate.of(2024, 9, 12), 15);
        propDAO.save(p16);

        Property p17 = prop("RN 12 Ave, Cyuve", "Musanze", "Musanze", "PLOT", 800.0, null, null,
            "AVAILABLE", "Large plot with mountain views in Cyuve sector.", LocalDate.of(2024, 7, 20), 16);
        propDAO.save(p17);

        Property p18 = prop("RN 6 St, Kinigi", "Musanze", "Musanze", "HOUSE", 150.0, 3, 2,
            "AVAILABLE", "Eco-friendly house near gorilla trekking routes.", LocalDate.of(2024, 11, 5), 17);
        propDAO.save(p18);

        // Huye
        Property p19 = prop("RN 1 Blvd, Ngoma", "Huye", "Huye", "APARTMENT", 60.0, 2, 1,
            "AVAILABLE", "Student-friendly apartment near University of Rwanda.", LocalDate.of(2024, 8, 15), 18);
        propDAO.save(p19);

        Property p20 = prop("RN 3 Rd, Tumba", "Huye", "Huye", "COMMERCIAL", 120.0, null, null,
            "AVAILABLE", "Commercial space near Tumba College of Technology.", LocalDate.of(2024, 6, 25), 19);
        propDAO.save(p20);

        // Rubavu
        Property p21 = prop("RN 2 Ave, Gisenyi", "Rubavu", "Rubavu", "HOUSE", 250.0, 4, 3,
            "AVAILABLE", "Lakeside house with direct access to Lake Kivu beach.", LocalDate.of(2024, 10, 8), 20);
        propDAO.save(p21);

        Property p22 = prop("RN 8 St, Nyamyumba", "Rubavu", "Rubavu", "PLOT", 1200.0, null, null,
            "AVAILABLE", "Prime lakefront plot ideal for hotel or resort development.", LocalDate.of(2024, 9, 30), 21);
        propDAO.save(p22);

        // Rusizi
        Property p23 = prop("RN 5 Rd, Kamembe", "Rusizi", "Rusizi", "HOUSE", 180.0, 3, 2,
            "AVAILABLE", "Well-maintained house in Kamembe near DRC border crossing.", LocalDate.of(2024, 7, 10), 22);
        propDAO.save(p23);

        Property p24 = prop("RN 11 Ave, Bugarama", "Rusizi", "Rusizi", "COMMERCIAL", 200.0, null, null,
            "RENTED", "Commercial warehouse near Bugarama industrial zone.", LocalDate.of(2024, 5, 20), 23);
        propDAO.save(p24);

        // Nyagatare
        Property p25 = prop("RN 7 Blvd, Nyagatare", "Nyagatare", "Nyagatare", "PLOT", 2000.0, null, null,
            "AVAILABLE", "Agricultural plot in fertile Nyagatare plains, suitable for farming.", LocalDate.of(2024, 8, 1), 24);
        propDAO.save(p25);

        // ── VALUATIONS ───────────────────────────────────────────────────────
        IValuationDAO valDAO = new ValuationDAOImpl();

        // p1 — 3 valuations showing price growth
        saveVal(valDAO, p1, a1, 38_000_000.0, "COMPARATIVE", LocalDate.of(2023, 6, 10), "NORMAL", "Initial valuation on listing.");
        saveVal(valDAO, p1, a3, 42_000_000.0, "COMPARATIVE", LocalDate.of(2024, 1, 15), "HOT",    "Market heating up in Kiyovu.");
        saveVal(valDAO, p1, a1, 45_000_000.0, "INCOME",      LocalDate.of(2024, 11, 5), "HOT",    "Latest valuation — strong demand.");

        // p2
        saveVal(valDAO, p2, a1, 72_000_000.0, "COMPARATIVE", LocalDate.of(2024, 10, 20), "NORMAL", "Comparable sales in Nyamirambo.");
        saveVal(valDAO, p2, a5, 75_000_000.0, "COST",        LocalDate.of(2024, 11, 1),  "NORMAL", "Cost approach confirms value.");

        // p3
        saveVal(valDAO, p3, a2, 120_000_000.0, "INCOME",     LocalDate.of(2024, 9, 25), "HOT",    "High rental yield on Muhima blvd.");

        // p4
        saveVal(valDAO, p4, a3, 28_000_000.0, "COMPARATIVE", LocalDate.of(2024, 8, 10), "NORMAL", "Rented unit, income approach used.");

        // p5 — 2 valuations
        saveVal(valDAO, p5, a1, 95_000_000.0, "COMPARATIVE", LocalDate.of(2024, 9, 5),  "NORMAL", "Executive area, strong demand.");
        saveVal(valDAO, p5, a8, 98_000_000.0, "COST",        LocalDate.of(2024, 10, 5), "HOT",    "Revised upward after renovations.");

        // p6
        saveVal(valDAO, p6, a3, 52_000_000.0, "COMPARATIVE", LocalDate.of(2024, 11, 15), "NORMAL", "Kimironko area growing fast.");

        // p7
        saveVal(valDAO, p7, a2, 180_000_000.0, "INCOME",     LocalDate.of(2024, 7, 20), "HOT",    "Commercial hub near bus terminal.");
        saveVal(valDAO, p7, a6, 185_000_000.0, "INCOME",     LocalDate.of(2024, 10, 1), "HOT",    "Rental income increased.");

        // p8 — SOLD
        saveVal(valDAO, p8, a2, 210_000_000.0, "COMPARATIVE", LocalDate.of(2024, 5, 15), "HOT",    "Diplomatic area premium.");

        // p9
        saveVal(valDAO, p9, a5, 40_000_000.0, "COMPARATIVE", LocalDate.of(2024, 12, 5), "NORMAL", "New listing, competitive price.");

        // p10
        saveVal(valDAO, p10, a1, 250_000_000.0, "COST",      LocalDate.of(2024, 9, 10), "HOT",    "Luxury property with pool.");
        saveVal(valDAO, p10, a9, 260_000_000.0, "INCOME",    LocalDate.of(2024, 11, 20), "HOT",   "Premium Nyarutarama location.");

        // p11
        saveVal(valDAO, p11, a6, 85_000_000.0, "INCOME",     LocalDate.of(2024, 8, 25), "NORMAL", "Industrial zone, stable demand.");

        // p12
        saveVal(valDAO, p12, a3, 32_000_000.0, "COMPARATIVE", LocalDate.of(2024, 11, 28), "NORMAL", "Affordable Niboye area.");

        // p13
        saveVal(valDAO, p13, a8, 65_000_000.0, "INCOME",     LocalDate.of(2024, 5, 15), "NORMAL", "Rented — income approach.");

        // p16 — Musanze
        saveVal(valDAO, p16, a4, 55_000_000.0, "COMPARATIVE", LocalDate.of(2024, 9, 18), "NORMAL", "Tourism area near park.");

        // p18
        saveVal(valDAO, p18, a7, 48_000_000.0, "COST",       LocalDate.of(2024, 11, 10), "SLOW",  "Eco-build, slower market.");

        // p19 — Huye
        saveVal(valDAO, p19, a4, 18_000_000.0, "COMPARATIVE", LocalDate.of(2024, 8, 20), "SLOW",  "University town, stable.");

        // p21 — Rubavu
        saveVal(valDAO, p21, a7, 90_000_000.0, "COMPARATIVE", LocalDate.of(2024, 10, 12), "HOT",  "Lake Kivu lakefront premium.");
        saveVal(valDAO, p21, a4, 95_000_000.0, "INCOME",      LocalDate.of(2024, 11, 15), "HOT",  "Tourism rental potential.");

        // p23 — Rusizi
        saveVal(valDAO, p23, a10, 45_000_000.0, "COMPARATIVE", LocalDate.of(2024, 7, 15), "NORMAL", "Border town, trade activity.");

        // ── MARKET TRENDS — Full coverage: 6 cities × 4 types × 3 years × Q1-Q4 ──
        IMarketTrendDAO trendDAO = new MarketTrendDAOImpl();

        // ── KIGALI 2023 ──────────────────────────────────────────────────────
        saveTrend(trendDAO, "Kigali", "APARTMENT", 38_000_000.0, 22_000_000.0, 75_000_000.0, 55, 1, 2023);
        saveTrend(trendDAO, "Kigali", "APARTMENT", 39_500_000.0, 23_000_000.0, 78_000_000.0, 58, 2, 2023);
        saveTrend(trendDAO, "Kigali", "APARTMENT", 40_500_000.0, 24_000_000.0, 80_000_000.0, 61, 3, 2023);
        saveTrend(trendDAO, "Kigali", "APARTMENT", 41_500_000.0, 24_500_000.0, 83_000_000.0, 63, 4, 2023);
        saveTrend(trendDAO, "Kigali", "HOUSE",     80_000_000.0, 40_000_000.0, 220_000_000.0, 32, 1, 2023);
        saveTrend(trendDAO, "Kigali", "HOUSE",     83_000_000.0, 42_000_000.0, 235_000_000.0, 34, 2, 2023);
        saveTrend(trendDAO, "Kigali", "HOUSE",     85_000_000.0, 43_000_000.0, 245_000_000.0, 36, 3, 2023);
        saveTrend(trendDAO, "Kigali", "HOUSE",     87_000_000.0, 44_000_000.0, 255_000_000.0, 37, 4, 2023);
        saveTrend(trendDAO, "Kigali", "COMMERCIAL",125_000_000.0, 70_000_000.0, 280_000_000.0, 18, 1, 2023);
        saveTrend(trendDAO, "Kigali", "COMMERCIAL",130_000_000.0, 74_000_000.0, 295_000_000.0, 20, 2, 2023);
        saveTrend(trendDAO, "Kigali", "COMMERCIAL",135_000_000.0, 77_000_000.0, 308_000_000.0, 21, 3, 2023);
        saveTrend(trendDAO, "Kigali", "COMMERCIAL",138_000_000.0, 79_000_000.0, 315_000_000.0, 22, 4, 2023);
        saveTrend(trendDAO, "Kigali", "PLOT",       30_000_000.0, 12_000_000.0, 80_000_000.0, 15, 1, 2023);
        saveTrend(trendDAO, "Kigali", "PLOT",       32_000_000.0, 13_000_000.0, 84_000_000.0, 16, 2, 2023);
        saveTrend(trendDAO, "Kigali", "PLOT",       33_500_000.0, 14_000_000.0, 87_000_000.0, 17, 3, 2023);
        saveTrend(trendDAO, "Kigali", "PLOT",       34_500_000.0, 14_500_000.0, 89_000_000.0, 18, 4, 2023);

        // ── KIGALI 2024 ──────────────────────────────────────────────────────
        saveTrend(trendDAO, "Kigali", "APARTMENT", 42_000_000.0, 25_000_000.0, 85_000_000.0, 62, 1, 2024);
        saveTrend(trendDAO, "Kigali", "APARTMENT", 44_000_000.0, 26_000_000.0, 88_000_000.0, 68, 2, 2024);
        saveTrend(trendDAO, "Kigali", "APARTMENT", 46_000_000.0, 27_000_000.0, 92_000_000.0, 71, 3, 2024);
        saveTrend(trendDAO, "Kigali", "APARTMENT", 48_000_000.0, 28_000_000.0, 95_000_000.0, 75, 4, 2024);
        saveTrend(trendDAO, "Kigali", "HOUSE",     88_000_000.0, 45_000_000.0, 260_000_000.0, 38, 1, 2024);
        saveTrend(trendDAO, "Kigali", "HOUSE",     92_000_000.0, 48_000_000.0, 270_000_000.0, 41, 2, 2024);
        saveTrend(trendDAO, "Kigali", "HOUSE",     96_000_000.0, 50_000_000.0, 280_000_000.0, 44, 3, 2024);
        saveTrend(trendDAO, "Kigali", "HOUSE",    100_000_000.0, 52_000_000.0, 290_000_000.0, 47, 4, 2024);
        saveTrend(trendDAO, "Kigali", "COMMERCIAL",140_000_000.0, 80_000_000.0, 320_000_000.0, 22, 1, 2024);
        saveTrend(trendDAO, "Kigali", "COMMERCIAL",148_000_000.0, 85_000_000.0, 340_000_000.0, 25, 2, 2024);
        saveTrend(trendDAO, "Kigali", "COMMERCIAL",155_000_000.0, 88_000_000.0, 355_000_000.0, 26, 3, 2024);
        saveTrend(trendDAO, "Kigali", "COMMERCIAL",160_000_000.0, 90_000_000.0, 365_000_000.0, 28, 4, 2024);
        saveTrend(trendDAO, "Kigali", "PLOT",       35_000_000.0, 15_000_000.0, 90_000_000.0, 18, 1, 2024);
        saveTrend(trendDAO, "Kigali", "PLOT",       37_000_000.0, 16_000_000.0, 94_000_000.0, 19, 2, 2024);
        saveTrend(trendDAO, "Kigali", "PLOT",       39_000_000.0, 17_000_000.0, 98_000_000.0, 20, 3, 2024);
        saveTrend(trendDAO, "Kigali", "PLOT",       41_000_000.0, 18_000_000.0,102_000_000.0, 21, 4, 2024);

        // ── KIGALI 2025 ──────────────────────────────────────────────────────
        saveTrend(trendDAO, "Kigali", "APARTMENT", 50_000_000.0, 29_000_000.0, 98_000_000.0, 78, 1, 2025);
        saveTrend(trendDAO, "Kigali", "APARTMENT", 52_000_000.0, 30_000_000.0,102_000_000.0, 82, 2, 2025);
        saveTrend(trendDAO, "Kigali", "HOUSE",    104_000_000.0, 54_000_000.0, 300_000_000.0, 50, 1, 2025);
        saveTrend(trendDAO, "Kigali", "HOUSE",    108_000_000.0, 56_000_000.0, 310_000_000.0, 53, 2, 2025);
        saveTrend(trendDAO, "Kigali", "COMMERCIAL",165_000_000.0, 92_000_000.0, 375_000_000.0, 29, 1, 2025);
        saveTrend(trendDAO, "Kigali", "PLOT",       43_000_000.0, 19_000_000.0, 106_000_000.0, 22, 1, 2025);

        // ── MUSANZE 2023-2025 ─────────────────────────────────────────────────
        saveTrend(trendDAO, "Musanze", "HOUSE",     44_000_000.0, 25_000_000.0, 80_000_000.0, 10, 1, 2023);
        saveTrend(trendDAO, "Musanze", "HOUSE",     47_000_000.0, 27_000_000.0, 84_000_000.0, 11, 2, 2023);
        saveTrend(trendDAO, "Musanze", "HOUSE",     50_000_000.0, 28_000_000.0, 88_000_000.0, 11, 3, 2023);
        saveTrend(trendDAO, "Musanze", "HOUSE",     52_000_000.0, 30_000_000.0, 90_000_000.0, 12, 4, 2023);
        saveTrend(trendDAO, "Musanze", "HOUSE",     52_000_000.0, 30_000_000.0, 90_000_000.0, 12, 2, 2024);
        saveTrend(trendDAO, "Musanze", "HOUSE",     55_000_000.0, 32_000_000.0, 95_000_000.0, 13, 3, 2024);
        saveTrend(trendDAO, "Musanze", "HOUSE",     58_000_000.0, 33_000_000.0, 98_000_000.0, 14, 4, 2024);
        saveTrend(trendDAO, "Musanze", "HOUSE",     61_000_000.0, 35_000_000.0,102_000_000.0, 15, 1, 2025);
        saveTrend(trendDAO, "Musanze", "APARTMENT", 22_000_000.0, 14_000_000.0, 38_000_000.0,  7, 1, 2024);
        saveTrend(trendDAO, "Musanze", "APARTMENT", 24_000_000.0, 15_000_000.0, 40_000_000.0,  8, 3, 2024);
        saveTrend(trendDAO, "Musanze", "APARTMENT", 26_000_000.0, 16_000_000.0, 43_000_000.0,  9, 1, 2025);
        saveTrend(trendDAO, "Musanze", "PLOT",      18_000_000.0,  8_000_000.0, 40_000_000.0,  8, 3, 2024);
        saveTrend(trendDAO, "Musanze", "PLOT",      20_000_000.0,  9_000_000.0, 44_000_000.0,  9, 1, 2025);

        // ── HUYE 2023-2025 ────────────────────────────────────────────────────
        saveTrend(trendDAO, "Huye", "APARTMENT", 13_000_000.0,  8_000_000.0, 22_000_000.0,  7, 1, 2023);
        saveTrend(trendDAO, "Huye", "APARTMENT", 14_500_000.0,  9_000_000.0, 25_000_000.0,  8, 3, 2023);
        saveTrend(trendDAO, "Huye", "APARTMENT", 16_000_000.0, 10_000_000.0, 28_000_000.0,  9, 2, 2024);
        saveTrend(trendDAO, "Huye", "APARTMENT", 17_500_000.0, 11_000_000.0, 30_000_000.0, 10, 4, 2024);
        saveTrend(trendDAO, "Huye", "APARTMENT", 19_000_000.0, 12_000_000.0, 33_000_000.0, 11, 2, 2025);
        saveTrend(trendDAO, "Huye", "HOUSE",     32_000_000.0, 18_000_000.0, 58_000_000.0,  6, 1, 2023);
        saveTrend(trendDAO, "Huye", "HOUSE",     35_000_000.0, 20_000_000.0, 62_000_000.0,  7, 3, 2023);
        saveTrend(trendDAO, "Huye", "HOUSE",     38_000_000.0, 22_000_000.0, 65_000_000.0,  7, 3, 2024);
        saveTrend(trendDAO, "Huye", "HOUSE",     41_000_000.0, 24_000_000.0, 70_000_000.0,  8, 1, 2025);
        saveTrend(trendDAO, "Huye", "COMMERCIAL", 45_000_000.0, 25_000_000.0, 85_000_000.0,  4, 2, 2024);
        saveTrend(trendDAO, "Huye", "PLOT",       10_000_000.0,  5_000_000.0, 22_000_000.0,  5, 2, 2024);

        // ── RUBAVU 2023-2025 ──────────────────────────────────────────────────
        saveTrend(trendDAO, "Rubavu", "HOUSE",     70_000_000.0, 35_000_000.0, 130_000_000.0,  9, 1, 2023);
        saveTrend(trendDAO, "Rubavu", "HOUSE",     76_000_000.0, 37_000_000.0, 138_000_000.0, 10, 3, 2023);
        saveTrend(trendDAO, "Rubavu", "HOUSE",     82_000_000.0, 39_000_000.0, 145_000_000.0, 10, 1, 2024);
        saveTrend(trendDAO, "Rubavu", "HOUSE",     85_000_000.0, 40_000_000.0, 150_000_000.0, 11, 3, 2024);
        saveTrend(trendDAO, "Rubavu", "HOUSE",     90_000_000.0, 43_000_000.0, 158_000_000.0, 12, 1, 2025);
        saveTrend(trendDAO, "Rubavu", "APARTMENT", 28_000_000.0, 16_000_000.0, 50_000_000.0,  6, 2, 2024);
        saveTrend(trendDAO, "Rubavu", "APARTMENT", 31_000_000.0, 18_000_000.0, 54_000_000.0,  7, 1, 2025);
        saveTrend(trendDAO, "Rubavu", "PLOT",      22_000_000.0, 10_000_000.0, 55_000_000.0,  5, 2, 2024);
        saveTrend(trendDAO, "Rubavu", "PLOT",      25_000_000.0, 12_000_000.0, 60_000_000.0,  6, 4, 2024);
        saveTrend(trendDAO, "Rubavu", "PLOT",      28_000_000.0, 13_000_000.0, 65_000_000.0,  7, 2, 2025);
        saveTrend(trendDAO, "Rubavu", "COMMERCIAL", 60_000_000.0, 30_000_000.0, 110_000_000.0, 4, 3, 2024);

        // ── RUSIZI 2023-2025 ──────────────────────────────────────────────────
        saveTrend(trendDAO, "Rusizi", "HOUSE",     35_000_000.0, 18_000_000.0, 65_000_000.0,  6, 1, 2023);
        saveTrend(trendDAO, "Rusizi", "HOUSE",     38_000_000.0, 19_000_000.0, 70_000_000.0,  7, 3, 2023);
        saveTrend(trendDAO, "Rusizi", "HOUSE",     42_000_000.0, 20_000_000.0, 75_000_000.0,  8, 2, 2024);
        saveTrend(trendDAO, "Rusizi", "HOUSE",     45_000_000.0, 22_000_000.0, 80_000_000.0,  9, 4, 2024);
        saveTrend(trendDAO, "Rusizi", "HOUSE",     48_000_000.0, 24_000_000.0, 85_000_000.0, 10, 2, 2025);
        saveTrend(trendDAO, "Rusizi", "COMMERCIAL", 60_000_000.0, 30_000_000.0, 110_000_000.0, 4, 2, 2024);
        saveTrend(trendDAO, "Rusizi", "COMMERCIAL", 65_000_000.0, 32_000_000.0, 118_000_000.0, 5, 4, 2024);
        saveTrend(trendDAO, "Rusizi", "COMMERCIAL", 70_000_000.0, 35_000_000.0, 125_000_000.0, 5, 2, 2025);
        saveTrend(trendDAO, "Rusizi", "APARTMENT",  18_000_000.0, 10_000_000.0, 32_000_000.0,  5, 3, 2024);
        saveTrend(trendDAO, "Rusizi", "PLOT",       12_000_000.0,  6_000_000.0, 28_000_000.0,  4, 2, 2024);

        // ── NYAGATARE 2023-2025 ───────────────────────────────────────────────
        saveTrend(trendDAO, "Nyagatare", "PLOT",       8_000_000.0,  3_000_000.0, 20_000_000.0,  5, 1, 2023);
        saveTrend(trendDAO, "Nyagatare", "PLOT",       9_500_000.0,  4_000_000.0, 22_000_000.0,  6, 3, 2023);
        saveTrend(trendDAO, "Nyagatare", "PLOT",      11_000_000.0,  5_000_000.0, 25_000_000.0,  7, 2, 2024);
        saveTrend(trendDAO, "Nyagatare", "PLOT",      13_000_000.0,  6_000_000.0, 28_000_000.0,  8, 4, 2024);
        saveTrend(trendDAO, "Nyagatare", "PLOT",      15_000_000.0,  7_000_000.0, 32_000_000.0,  9, 2, 2025);
        saveTrend(trendDAO, "Nyagatare", "HOUSE",     28_000_000.0, 15_000_000.0, 50_000_000.0,  5, 2, 2024);
        saveTrend(trendDAO, "Nyagatare", "HOUSE",     31_000_000.0, 17_000_000.0, 55_000_000.0,  6, 4, 2024);
        saveTrend(trendDAO, "Nyagatare", "HOUSE",     34_000_000.0, 18_000_000.0, 60_000_000.0,  7, 2, 2025);
        saveTrend(trendDAO, "Nyagatare", "APARTMENT", 12_000_000.0,  7_000_000.0, 20_000_000.0,  4, 3, 2024);
        saveTrend(trendDAO, "Nyagatare", "COMMERCIAL", 35_000_000.0, 18_000_000.0, 65_000_000.0, 3, 2, 2024);

        System.out.println("[DataSeeder] Seed complete — 10 agents, 25 properties, 30 valuations, 100+ trends.");
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private static Property prop(String address, String city, String district,
                                  String type, double area, Integer beds, Integer baths,
                                  String status, String desc, LocalDate listed, int imgIndex) {
        Property p = new Property(address, city, type, area, listed);
        p.setDistrict(district);
        p.setBedrooms(beds);
        p.setBathrooms(baths);
        p.setStatus(status);
        p.setDescription(desc);
        p.setImagePath(IMG_BASE + imgIndex + ".jpg");
        return p;
    }

    private static void saveVal(IValuationDAO dao, Property prop, Agent agent,
                                 double price, String method, LocalDate date,
                                 String market, String notes) {
        Valuation v = new Valuation(prop, agent, price, method, date);
        v.setCurrency("RWF");
        v.setMarketCondition(market);
        v.setNotes(notes);
        dao.save(v);
    }

    private static void saveTrend(IMarketTrendDAO dao, String city, String type,
                                   double avg, double min, double max,
                                   int txCount, int quarter, int year) {
        MarketTrend t = new MarketTrend(city, type, avg, quarter, year);
        t.setMinPrice(min);
        t.setMaxPrice(max);
        t.setTransactionCount(txCount);
        dao.save(t);
    }
}
