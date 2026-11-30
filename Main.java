import java.util.Scanner;

void main() {
        int userClassId = -1;
        int budget;     //in keys
        boolean confirmed;
        double delta = 0.000001;

        String hatPref;

        String titleString = """
                TF2 Gift Planner :D
                ----------------------------\s""";

        Scanner input = new Scanner(System.in);
        System.out.println(titleString);
        System.out.print("Type \"faq\" if you are confused about what this project is about ");
        System.out.print("or the jargon surrounding TF2 and its items.\n");

        String faqChoice = input.nextLine();

        if (faqChoice.equalsIgnoreCase("faq")) {
            FAQ();
        }
        System.out.println("If you would like access a specific person's most played class " +
                "instead of manually choosing a class, please input their steamID. (steamid64 or vanityURL only)");

    boolean foundClass = false;

    String responseToID = input.nextLine();

    if (!responseToID.isBlank()) {
            SteamApiHandler x = new SteamApiHandler();
            String userClassFromSteam = x.MostPlayedClass(responseToID);

            if (userClassFromSteam != null) {
                foundClass = true;
                switch (userClassFromSteam) {
                    case "scout" -> userClassId = 0;
                    case "soldier" -> userClassId = 1;
                    case "pyro"  -> userClassId = 2;
                    case "demoman"-> userClassId = 3;
                    case "heavy"-> userClassId = 4;
                    case "engineer" -> userClassId = 5;
                    case "medic"  -> userClassId = 6;
                    case "sniper"  -> userClassId = 7;
                    case "spy" -> userClassId = 8;
                    default -> {
                        System.out.println("Unable to find statistics for this user.");
                        foundClass = false;
                    }
                }
                if (foundClass) {
                    System.out.printf("Found user's most played class: %s.\n", userClassFromSteam);
                }

            }
        }

    if (!foundClass) {
        do {
            System.out.println("What class are you planning a gift for?");
            String classType = input.next();
            String classTypeLower = classType.toLowerCase();
            input.nextLine();

            switch (classTypeLower) {
                case "scout" -> userClassId = 0;
                case "soldier" -> userClassId = 1;
                case "pyro" -> userClassId = 2;
                case "demoman", "demo" -> userClassId = 3;
                case "heavy", "pootis" -> userClassId = 4;
                case "engineer", "engi" -> userClassId = 5;
                case "medic" -> userClassId = 6;
                case "sniper" -> userClassId = 7;
                case "spy" -> userClassId = 8;
                default -> System.out.println("Invalid class. Please enter a valid TF2 class.");
            }
        } while (userClassId == -1);
    }

        while (true) {
            System.out.println("What is the budget for this gift? (min. 1 key)");

            if (input.hasNextInt()) {
                budget = input.nextInt();

                if (budget >= 1) {
                    break;
                }
            } else {
                input.next();
            }
            System.out.println("Invalid budget. Please enter an integer of at least 1.");
        }

    budgetCalculator b = new budgetCalculator(71);
    double currentBudgetInRef = b.keysToRef(budget);

    System.out.println("Try to use live key price for budget conversion? (Y/N)");
    input.nextLine();

    while(true) {
        String choice = input.nextLine();
        if (choice.equalsIgnoreCase("y") || choice.equalsIgnoreCase("yes")) {
            double tempKeyPrice = b.pullKeyPrice();
            if (tempKeyPrice < delta) {
                System.out.println("Unable to pull live key price. Falling back on offline price.");
                break;
            } else {
                System.out.print("Successfully pulled key price from API. ");
                b.setKeyPrice(tempKeyPrice);
            }
            currentBudgetInRef = b.keysToRef(budget);
            break;
        } else if (choice.equalsIgnoreCase("n") || choice.equalsIgnoreCase("no")) {
            break;
        } else {
            System.out.println("Invalid input. Please enter a valid input.");
        }
    }
    System.out.printf("Budget in refined metal is: %.2f%n",currentBudgetInRef);

    do {
        System.out.println("What type of hat do you want for this gift? Cute/Silly, Cool or Both?");
        String hatPrefTemp = input.next();
        String hatPrefTempLowerCase = hatPrefTemp.toLowerCase();
        input.nextLine();

        switch (hatPrefTempLowerCase) {
            case "cute","silly","cute/silly","cutesilly","cute and silly", "cute silly", "cute & silly",
                 "cute n silly" -> hatPref = "cute";
            case "cool" -> hatPref = "cool";
            case "both"  -> hatPref = "both";

            default -> {
                hatPref = "invalid";
                System.out.println("Invalid preference. Please enter a valid preference.");
            }
        }
    } while (hatPref.equals("invalid"));

    System.out.println("Loading database...");

    ItemList List = new ItemList();
    ItemBase Base = new ItemBase();
    List.createFullItemBase(Base);

    ArrayList<Item> PrimaryWeaponList = List.load(userClassId, "Weapon", 0, Base, null);
    ArrayList<Item> SecondaryWeaponList = List.load(userClassId, "Weapon", 1, Base,null);
    ArrayList<Item> MeleeWeaponList = List.load(userClassId, "Weapon", 2, Base,null);
    ArrayList<Item> HatList = List.load(userClassId, "Hat", 0, Base,hatPref);
    ArrayList<Item> SpecialWeaponList = List.load(userClassId, "Weapon", 100, Base, null);
    Item blank = new Item("placeholder");
    Item PrimaryWeaponChoice = blank;
    Item SecondaryWeaponChoice = blank;
    Item MeleeWeaponChoice = blank;
    Item SpecialWeaponChoice = blank;
    Item HatChoice = blank;

    System.out.println("Pick a primary weapon. Press enter to continue.");

    input.nextLine();

    confirmed = false;

    while (!confirmed) {
        PrimaryWeaponChoice = Choose(PrimaryWeaponList,currentBudgetInRef);

        if (PrimaryWeaponChoice.getName().equals("emptyItem")) {
            break;
        }
        while (true) {
            if (PrimaryWeaponChoice.getPrice() > 71) {
                System.out.println("Would you like to try to use the live price for this item?");
                while (true) {
                    String choice = input.nextLine();
                    if (choice.equalsIgnoreCase("y") || choice.equalsIgnoreCase("yes")) {
                        double newPrice = b.findApiPrice(PrimaryWeaponChoice);
                        if (newPrice < delta) {
                            break;
                        }
                        PrimaryWeaponChoice.setPrice(newPrice);
                        System.out.printf("Successfully updated price! New price is %.2f%n",
                                PrimaryWeaponChoice.getPrice());

                        break;
                    } else if (choice.equalsIgnoreCase("n") || choice.equalsIgnoreCase("no")) {
                        break;
                    } else {
                        System.out.println("Invalid input. Please enter a valid input.");
                    }
                }
            }
            System.out.printf("Confirm: Is \"%s\" your choice? This would leave you with %.2f refined left.(Y/N)%n",
                    PrimaryWeaponChoice.getQualityAndName(), currentBudgetInRef - PrimaryWeaponChoice.getPrice());

            String choice = input.nextLine();

            if (choice.equalsIgnoreCase("y") || choice.equalsIgnoreCase("yes")) {
                confirmed = true;
                break;
            } else if (choice.equalsIgnoreCase("n") || choice.equalsIgnoreCase("no")) {
                break;
            } else {
                System.out.println("Invalid input. Please enter a valid input.");
            }
        }
    }

    currentBudgetInRef -= PrimaryWeaponChoice.getPrice();

    System.out.println("Pick a secondary weapon. Press enter to continue.");

    input.nextLine();

    confirmed = false;

    while (!confirmed) {
        SecondaryWeaponChoice = Choose(SecondaryWeaponList,currentBudgetInRef);

        if (SecondaryWeaponChoice.getName().equals("emptyItem")) {
            break;
        }
        while (true) {
            if (SecondaryWeaponChoice.getPrice() > 71) {
                System.out.println("Would you like to try to use the live price for this item?");
                while (true) {
                    String choice = input.nextLine();
                    if (choice.equalsIgnoreCase("y") || choice.equalsIgnoreCase("yes")) {
                        double newPrice = b.findApiPrice(SecondaryWeaponChoice);
                        if (newPrice < delta) {
                            break;
                        }
                        SecondaryWeaponChoice.setPrice(newPrice);
                        System.out.printf("Successfully updated price! New price is %.2f%n",
                                SecondaryWeaponChoice.getPrice());

                        break;
                    } else if (choice.equalsIgnoreCase("n") || choice.equalsIgnoreCase("no")) {
                        break;
                    } else {
                        System.out.println("Invalid input. Please enter a valid input.");
                    }
                }
            }
            System.out.printf("Confirm: Is \"%s\" your choice? This would leave you with %.2f refined left.(Y/N)%n",
                    SecondaryWeaponChoice.getQualityAndName(), currentBudgetInRef - SecondaryWeaponChoice.getPrice());

            String choice = input.nextLine();

            if (choice.equalsIgnoreCase("y") || choice.equalsIgnoreCase("yes")) {
                confirmed = true;
                break;
            } else if (choice.equalsIgnoreCase("n") || choice.equalsIgnoreCase("no")) {
                break;
            } else {
                System.out.println("Invalid input. Please enter a valid input.");
            }
        }
    }

    currentBudgetInRef -= SecondaryWeaponChoice.getPrice();

    System.out.println("Pick a melee weapon. Press enter to continue.");

    input.nextLine();
    confirmed = false;

    while (!confirmed) {
        MeleeWeaponChoice = Choose(MeleeWeaponList,currentBudgetInRef);

        if (MeleeWeaponChoice.getName().equals("emptyItem")) {
            break;
        }
        while (true) {
            if (MeleeWeaponChoice.getPrice() > 71) {
                System.out.println("Would you like to try to use the live price for this item?");
                while (true) {
                    String choice = input.nextLine();
                    if (choice.equalsIgnoreCase("y") || choice.equalsIgnoreCase("yes")) {
                        double newPrice = b.findApiPrice(MeleeWeaponChoice);
                        if (newPrice < delta) {
                            break;
                        }
                        MeleeWeaponChoice.setPrice(newPrice);
                        System.out.printf("Successfully updated price! New price is %.2f%n",
                                MeleeWeaponChoice.getPrice());

                        break;
                    } else if (choice.equalsIgnoreCase("n") || choice.equalsIgnoreCase("no")) {
                        break;
                    } else {
                        System.out.println("Invalid input. Please enter a valid input.");
                    }
                }
            }
            System.out.printf("Confirm: Is \"%s\" your choice? This would leave you with %.2f refined left.(Y/N)%n",
                    MeleeWeaponChoice.getQualityAndName(), currentBudgetInRef - MeleeWeaponChoice.getPrice());

            String choice = input.nextLine();

            if (choice.equalsIgnoreCase("y") || choice.equalsIgnoreCase("yes")) {
                confirmed = true;
                break;
            } else if (choice.equalsIgnoreCase("n") || choice.equalsIgnoreCase("no")) {
                break;
            } else {
                System.out.println("Invalid input. Please enter a valid input.");
            }
        }
    }

    currentBudgetInRef -= MeleeWeaponChoice.getPrice();

    if (userClassId == 5 ||userClassId == 8 ) {

        System.out.println("Pick a 4th slot weapon. Press enter to continue.");

        input.nextLine();

        confirmed = false;

        while (!confirmed) {
            SpecialWeaponChoice = Choose(SpecialWeaponList,currentBudgetInRef);

            if (SpecialWeaponChoice.getName().equals("emptyItem")) {
                break;
            }
            while (true) {
                if (SpecialWeaponChoice.getPrice() > 71) {
                    System.out.println("Would you like to try to use the live price for this item?");
                    while (true) {
                        String choice = input.nextLine();
                        if (choice.equalsIgnoreCase("y") || choice.equalsIgnoreCase("yes")) {
                            double newPrice = b.findApiPrice(SpecialWeaponChoice);
                            if (newPrice < delta) {
                                break;
                            }
                            SpecialWeaponChoice.setPrice(newPrice);
                            System.out.printf("Successfully updated price! New price is %.2f%n",
                                    SpecialWeaponChoice.getPrice());

                            break;
                        } else if (choice.equalsIgnoreCase("n") || choice.equalsIgnoreCase("no")) {
                            break;
                        } else {
                            System.out.println("Invalid input. Please enter a valid input.");
                        }
                    }
                }
                System.out.printf("Confirm: Is \"%s\" your choice? This would leave you with %.2f refined left.(Y/N)%n",
                        SpecialWeaponChoice.getQualityAndName(), currentBudgetInRef - SpecialWeaponChoice.getPrice());

                String choice = input.nextLine();

                if (choice.equalsIgnoreCase("y") || choice.equalsIgnoreCase("yes")) {
                    confirmed = true;
                    break;
                } else if (choice.equalsIgnoreCase("n") || choice.equalsIgnoreCase("no")) {
                    break;
                } else {
                    System.out.println("Invalid input. Please enter a valid input.");
                }
            }
        }
    }

    System.out.println("Pick a hat. Press enter to continue.");

    input.nextLine();

    confirmed = false;

    while (!confirmed) {
        HatChoice = Choose(HatList, currentBudgetInRef);

        if (HatChoice.getName().equals("emptyItem")) {
            break;
        }

        while (true) {
            if (HatChoice.getPrice() > 71) {
                System.out.println("Would you like to try to use the live price for this item?");
                while (true) {
                    String choice = input.nextLine();
                    if (choice.equalsIgnoreCase("y") || choice.equalsIgnoreCase("yes")) {
                        double newPrice = b.findApiPrice(HatChoice);
                        if (newPrice < delta) {
                            break;
                        }
                        HatChoice.setPrice(newPrice);
                        System.out.printf("Successfully updated price! New price is %.2f%n",
                                HatChoice.getPrice());

                        break;
                    } else if (choice.equalsIgnoreCase("n") || choice.equalsIgnoreCase("no")) {
                        break;
                    } else {
                        System.out.println("Invalid input. Please enter a valid input.");
                    }
                }
            }
            System.out.printf("Confirm: Is \"%s\" your choice? This would leave you with %.2f refined left. " +
                            "Type \"show\" to show a picture of this hat inside your browser. (Y/N)%n",
                    HatChoice.getQualityAndName(), currentBudgetInRef - HatChoice.getPrice());

            String choice = input.nextLine();

            if (choice.equalsIgnoreCase("y") || choice.equalsIgnoreCase("yes")) {
                confirmed = true;
                break;
            } else if (choice.equalsIgnoreCase("n") || choice.equalsIgnoreCase("no")) {
                break;
            } else if (choice.equalsIgnoreCase("show")) {
                HatChoice.loadURL();
                ImageHandler.OpenImage(HatChoice.getUrl());
            } else {
                System.out.println("Invalid input. Please enter a valid input.");
            }
        }
    }
    currentBudgetInRef -= HatChoice.getPrice();

    System.out.println("Your final gift!!!");

    System.out.println(PrimaryWeaponChoice);
    System.out.println(SecondaryWeaponChoice);
    System.out.println(MeleeWeaponChoice);
    if (userClassId == 4 || userClassId == 8) {
        System.out.println(SpecialWeaponChoice);
    }
    System.out.println(HatChoice);

    System.out.printf("You have %.2f ref left!%n", currentBudgetInRef);


}


public Item Choose(ArrayList<Item> itemList, double budget) {
    Scanner input = new Scanner(System.in);
    int choiceNum;

    System.out.printf("You have %.2f ref left in your budget.%n", budget);

    ArrayList<Item> sortedList = SortUtil.SortByPrice(itemList);

        int listNum = 0;
        for (Item item : sortedList) {
            if (item.getPrice() <= budget) {
                listNum++;
                System.out.printf("(%d) %s%n", listNum, item);
            } else {
                break;
            }

        }
        if (listNum == 0) {
            System.out.println("There are no items within your remaining budget.");
            return new Item("emptyItem");
        }
        while (true) {
        if (input.hasNextInt()) {
            int choice = input.nextInt();

            if (choice > 0 && choice <= listNum) {
                choiceNum = choice;
                break;
            } else {
                System.out.println("Invalid input. Please choose a valid option.");
            }
        } else {
            System.out.println("Invalid input. Please choose a valid option.");
            input.next();
        }
    }

    return sortedList.get(choiceNum - 1);

}

public static void FAQ() {
    boolean exitTime = false;
    Scanner input = new Scanner(System.in);
    do {


        System.out.println("===== FAQ =====");
        System.out.println("(1) What is TF2?");
        System.out.println("(2) What are the TF2 classes?");
        System.out.println("(3) What are the different item types?");
        System.out.println("(4) What do item qualities mean?");
        System.out.println("(5) How does the budget system work?");
        System.out.println("(6) Exit");

        if (input.hasNextInt()) {
            int choice = input.nextInt();

            if (choice > 0 && choice <= 6) {
                switch (choice) {
                    case 1, 2, 3, 4, 5 -> System.out.println(faqAnswer(choice));
                    case 6 -> exitTime = true;
                }
                if (!exitTime) {
                    System.out.println("Press any button to continue.");
                    input.nextLine();
                }

                input.nextLine();
            } else {
                System.out.println("Invalid input. Please choose a valid option.");
            }
        } else {
            System.out.println("Invalid input. Please choose a valid option.");
            input.next();
        }
    } while (!exitTime);
}

public static String faqAnswer(int choice) {
    String answerOne = """
            Team Fortress 2, commonly abbreviated to TF2, is a multiplayer first-person shooter game developed and
            published by Valve. It was originally released in October 2007 for Windows. Players compete on two opposing
            teams, RED and BLU, and choose from nine character classes.
            """;


    String answerTwo = """
            The 9 character classes are Scout, Soldier, Pyro, Demoman, Heavy, Engineer, Medic, Sniper and Spy.
            """;

    String answerThree = """
            TF2 has an item system including unique weapons and cosmetics. Different weapons have
            different properties, including different strengths, weaknesses, and gameplay effects. Some weapons are
            only able to be used by a single class, while others are able to be used by some or every class.
            Cosmetics in TF2 are wearable items that appear on a player's model, such as hats, different clothes,
            or other accessories.
           """;

    String answerFour = """
            There are many different qualities an item could be.
            
            The Unique quality is the most common item quality, and has no special features. It is regarded as
            the default item quality.
            
            The Strange quality tracks events and records them under the description of the item, making it viewable to
            both the owner and other players. Generally, weapons will track kills using that weapon, and cosmetics will
            track points scored while wearing the item.
            
            The Vintage quality designates obtained items that were Unique quality before the 2010 "Mann-Conomy Update".
            They are functionally and visually identical to their Unique counterparts.
            
            The Genuine quality designates items obtained through cross-game promotions or in-game events,
            distinguishing them from the same items gained via other methods. They are also functionally and visually
            identical to their Unique counterparts.
            
            Item qualities play a factor in determining the worth of an item, but it is not the only factor.
            Rarity, demand, and other variable factors also matter too.
            """;

    String answerFive = """
            The real-world value of a TF2 item is usually measured by its worth in keys or ref.
            
            Items can be smelted into scrap metal, which eventually combines into refined metal. One refined metal,
            commonly, abbreviated as ref, is generally worth around 0.02 - 0.04$ USD.
            
            A key, an item needed to open crates, which when opened, give items, is able to be purchased
            for 2.49$ in the in-game store. Usually, it is cheaper from third-party vendors. Keys can be converted to
            refined, although the value fluctuates.
            """;

    return switch (choice) {
        case 1 -> answerOne;
        case 2 -> answerTwo;
        case 3 -> answerThree;
        case 4 -> answerFour;
        case 5 -> answerFive;
        default -> "Invalid choice.";
    };
}