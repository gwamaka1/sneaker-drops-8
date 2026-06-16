package com.pluralsight.sneakerdrops8;

import com.pluralsight.sneakerdrops.datapackage.BrandRepository;
import com.pluralsight.sneakerdrops.datapackage.SneakerRepository;
import com.pluralsight.sneakerdrops.models.Brand;
import com.pluralsight.sneakerdrops.models.Sneaker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Scanner;

@Component
public class StartUpRunner implements CommandLineRunner {
    private final BrandRepository brandRepository;
    private final SneakerRepository sneakerRepository;
    @Autowired
    public StartUpRunner(BrandRepository brandRepository, SneakerRepository sneakerRepository){
        this.brandRepository = brandRepository;
        this.sneakerRepository = sneakerRepository;
    }
    @Override
    public void run(String... args){
        seedData();
        Scanner scanner = new Scanner(System.in);
        boolean running = true;
        while(running){
            System.out.println("\n=== Sneaker Library ===");
            System.out.println("1) List all Sneakers");
            System.out.println("2) Find by model");
            System.out.println("3) find by less than price");
            System.out.println("4) Find by release year");
            System.out.println("5) Advanced search (price + year)");
            System.out.println("6) View one sneaker by id");
            System.out.println("7) Add a sneaker");
            System.out.println("8) Update a sneaker's price");
            System.out.println("9) Delete a sneaker");
            System.out.println("0) Quit");
            System.out.print("Choose: ");

            switch (scanner.nextInt()){
                case 1:
                    listSneakers();
                case 2:
                    findByModelContaining(scanner);
                case 3:
                    findByPriceLessThan(scanner);
                case 4:
                    findByReleaseYear(scanner);
                case 5:
                    advancedSearch(scanner);
                case 6:
                    viewById(scanner);
                case 7:
                    addSneaker(scanner);
                case 8:
                    updatePrice(scanner);
                case 9:
                    deleteSneaker(scanner);
                case 0:
                    running = false;

                default:
                    System.out.println("Unknown option.");

            }
        }
        for(Brand b: brandRepository.findAll()){
            System.out.println(b.getId()+" "+ " "+" "+ b.getName());
        }


    }
    private void listSneakers() {
        System.out.println("You have " + sneakerRepository.count() + " sneakers:");
        for (Sneaker s : sneakerRepository.findAll()) {
            System.out.println(s.getModel() + " - $" + s.getPrice() + " (" + s.getReleaseYear() + ")");

        }
    }

    private void seedData(){
        if(brandRepository.count() == 0){
            brandRepository.save(new Brand("Nike"));
            brandRepository.save(new Brand("UnderArmor"));
            brandRepository.save(new Brand("Adidas"));
            brandRepository.save(new Brand("Lululemon"));

        }
        if(sneakerRepository.count()==0){
           sneakerRepository.save(new Sneaker("blackcats",120.00,2015));
            sneakerRepository.save(new Sneaker("lightning",130.00,2013));
            sneakerRepository.save(new Sneaker("moonwash",150.00,2005));
            sneakerRepository.save(new Sneaker("underground",100.00,1995));

        }
    }

    private void findByModelContaining(Scanner scanner){
        scanner.nextLine();
        System.out.println("Model:");
        String model = scanner.nextLine();
        for( Sneaker s: sneakerRepository.findByModelContaining(model)){
            System.out.println(s.getModel());
        }


    }

    private void findByPriceLessThan(Scanner scanner){
        System.out.println("Price:");
        double price = scanner.nextDouble();
        for(Sneaker s: sneakerRepository.findByPriceLessThan(price)){
            System.out.println(s.getModel()+": "+ s.getPrice());
        }

    }

    private void findByReleaseYear(Scanner scanner){
        System.out.println("Year:");
        int year = scanner.nextInt();
        for(Sneaker s: sneakerRepository.findByReleaseYear(year)){
            System.out.println(s.getModel()+": "+s.getReleaseYear());
        }

    }
    private void advancedSearch(Scanner scanner) {
        System.out.print("Max price: ");
        double maxPrice = scanner.nextDouble();
        System.out.print("Minimum Year: ");
        int minYear = scanner.nextInt();
        for (Sneaker s : sneakerRepository.search(maxPrice, minYear)) {
            System.out.println(s.getModel() + " (" + s.getPrice() + ", " + s.getReleaseYear()+ ")");
        }
    }
    private void viewById(Scanner scanner) {
        System.out.print("Sneaker id: ");
        long id = scanner.nextLong();
        Sneaker sneaker = sneakerRepository.findById(id).orElse(null);
        if (sneaker == null) {
            System.out.println("No sneaker with that id.");
        } else {
            System.out.println(sneaker.getId() + " - " + sneaker.getModel());
        }
    }
    private void addSneaker(Scanner scanner) {
        scanner.nextLine(); // clear the leftover newline
        System.out.print("Model: ");
        String model = scanner.nextLine();
        System.out.print("Price: ");
        int price = scanner.nextInt();
        System.out.print("Release Year: ");
        int releaseYear = scanner.nextInt();
        sneakerRepository.save(new Sneaker(model, price, releaseYear));
        System.out.println("Added!");
    }
    private void updatePrice(Scanner scanner) {
        System.out.print("Sneaker id: ");
        long id = scanner.nextLong();
        Sneaker sneaker = sneakerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("No sneaker with id " + id));
        System.out.print("New price: ");
        sneaker.setPrice(scanner.nextDouble());
        sneakerRepository.save(sneaker);
        System.out.println("Updated!");
    }
    private void deleteSneaker(Scanner scanner) {
        System.out.print("sneaker id: ");
        long id = scanner.nextLong();
        if (sneakerRepository.existsById(id)) {
            sneakerRepository.deleteById(id);
            System.out.println("Deleted.");
        } else {
            System.out.println("No sneaker with that id.");
        }
    }

}


