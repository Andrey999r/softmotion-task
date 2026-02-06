package com.softmotion;

import com.softmotion.db.DatabaseService;
import com.softmotion.xml.XmlService;

import java.util.Scanner;


public class App {
    public static void main(String[] args) {
        XmlService xmlService = new XmlService();
        DatabaseService dbService = new DatabaseService();
        GeneralService service = new GeneralService(xmlService, dbService);

        int choice;
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("Вам будет предложено 4 функции, введите число от 1 до 5\n" +
                "1, если хотите обновить всю структуру таблицы\n" +
                "2, если хотите обновить конкретную таблицу\n" +
                "3, если хотите получить список всех таблиц из XMl-файла\n" +
                "4, если хотите получить SQL-команду создания указанной вами таблицы\n" +
                "5, если хотите завершить выполнение программы\n");
            choice = sc.nextInt();
            sc.nextLine();
            switch (choice) {
                case 1:
                    service.update();
                    break;
                case 2:
                    System.out.println("Введите название таблицы:");
                    String tableName = sc.nextLine();
                    service.update(tableName);
                    break;
                case 3:
                    System.out.println(service.getTableNames());
                    break;
                case 4:
                    System.out.println("Введите название таблицы:");
                    String name = sc.next();
                    System.out.println(service.getTableDdl(name));
                    break;
                case 6:
                    System.out.println("Старт тестирования\n");
                    service.test();
                    break;
                case 5:
                    System.out.println("Завершение программы");
                    return;
                default:
                    System.out.println("Введите число от 1 до 5!");
            }
        }

    }
}
