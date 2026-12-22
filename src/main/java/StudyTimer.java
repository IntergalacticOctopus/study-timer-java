public final class StudyTimer {
    static long totalMinutes(int sessions, int focus, int pause) {
        if (sessions < 1 || focus < 1 || pause < 0) {
            throw new IllegalArgumentException("Invalid study plan");
        }
        return (long) sessions * focus + (long) (sessions - 1) * pause;
    }

    public static void main(String[] args) throws java.io.IOException {
        if (args.length == 1 && args[0].equals("serve")) {
            StudyServer.start(8080);
            return;
        }
        try {
            if (args.length != 3) throw new IllegalArgumentException();
            long minutes = totalMinutes(Integer.parseInt(args[0]),
                    Integer.parseInt(args[1]), Integer.parseInt(args[2]));
            System.out.printf("Total: %d h %02d min%n", minutes / 60, minutes % 60);
        } catch (IllegalArgumentException ex) {
            System.err.println("Usage: java -jar study-timer.jar <sessions> <focusMin> <breakMin>");
            System.err.println("Sessions and focus must be positive. Breaks may be zero.");
            System.exit(1);
        }
    }
}
