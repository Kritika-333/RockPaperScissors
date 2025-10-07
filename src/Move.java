public enum Move {
    ROCK, PAPER, SCISSORS;

    public Move beatenBy() {
        switch (this) {
            case ROCK: return PAPER;
            case PAPER: return SCISSORS;
            case SCISSORS: return ROCK;
            default: return ROCK;
        }
    }

    public Move beats() {
        switch (this) {
            case ROCK: return SCISSORS;
            case PAPER: return ROCK;
            case SCISSORS: return PAPER;
            default: return ROCK;
        }
    }

    public static Move fromString(String s) {
        if (s == null) return null;
        s = s.trim().toUpperCase();
        switch (s) {
            case "ROCK": return ROCK;
            case "PAPER": return PAPER;
            case "SCISSORS": return SCISSORS;
            default: throw new IllegalArgumentException("Unknown move: " + s);
        }
    }
}
