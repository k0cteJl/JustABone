package ru.k0cteJl.api.formatter;

public enum FormatterPriority {
    LOW {
        public int getWeight() {
            return 0;
        }
    },
    MEDIUM {
        public int getWeight() {
            return 1;
        }
    },
    HIGH {
        public int getWeight() {
            return 2;
        }
    },
    HIGHEST {
        public int getWeight() {
            return 3;
        }
    };

    abstract public int getWeight();
}
