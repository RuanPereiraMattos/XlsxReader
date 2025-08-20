package com.ruanmattos.xlsx_reader;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.raiovack.mysql.MySQL;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import javax.swing.*;
import java.io.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * @author Ruan Pereira Mattos
 * Class created only to be able to read Google Sheet "Atividade_Tecnica_Java_DB.xlsx" from Usig Group recruitment
 */
public class XlsxReader {

    /**
     * Main constructor that receive file from public static void main(Stirng[] args) and then pass the file to these functions:
     * <p>
     * readSheetCargo
     * <p>
     * readSheetVencimentos
     * <p>
     * readSheetCargoVencimentos
     * <p>
     * readSheetPessoa
     *
     * @param file this is the .xlsx file to read the sheets: Cargo, Vencimentos, Cargo Vencimentos, Pessoa
     * @throws IOException  Exceptions that can be generated inside all the functions above when trying to read the sheets
     * @throws SQLException Exception that can be generated inside all the functions above when trying to insert sheets information into mysql
     */
    public XlsxReader(File file) throws IOException, SQLException {
        System.out.println(file.getName());
        createAndConfiDatabase();
        readSheetCargo(file);
        readSheetVencimentos(file);
        readSheetCargoVencimentos(file);
        readSheetPessoas(file);
    }

    /**
     * Função criada para criar os bancos de dados para esse recrutamento
     * <p>
     * Tabelas:
     * <p>
     * 1 - Cargo
     * <p>
     * 2 - Pessoa
     * <p>
     * 3 - Vencimentos
     * <p>
     * 4 - Cargo Vencimentos
     * <p>
     * 5 - Pessoa Salario Consolidado
     *
     * @throws SQLException
     */
    private void createAndConfiDatabase() throws SQLException {
        MySQL mySQL = new MySQL("admin", "admin");
        mySQL.use("esig_group_recrutamento_one");
        String sql = """
                create table if not exists cargo(
                	id int not null auto_increment,
                    nome varchar(255) not null,
                    primary key (id));
                """;
        Statement st = mySQL.connection.createStatement();
        int executeUpdate = st.executeUpdate(sql);
        if (executeUpdate == 0)
            System.out.println("Database created");
        sql = """
                create table pessoa(
                    id int not null auto_increment,
                    nome varchar(255) not null,
                    cidade varchar(255) not null,
                    email varchar(255) not null,
                    cep char(9) not null,
                    endereco varchar(255) not null,
                    pais varchar(255) not null,
                    usuario varchar(255) not null,
                    telefone varchar(255) not null,
                    data_nascimento date not null,
                    cargo_id int not null,
                    primary key (id),
                    foreign key (cargo_id) references cargo (id));
                """;
        st = mySQL.connection.createStatement();
        executeUpdate = st.executeUpdate(sql);
        if (executeUpdate == 0)
            System.out.println("Database created");
        sql = """
                create table vencimentos(
                    id int not null auto_increment,
                    descricao varchar(255) not null,
                    valor int not null,
                    tipo enum("DEBITO", "CREDITO"),
                    primary key (id));
                """;
        st = mySQL.connection.createStatement();
        executeUpdate = st.executeUpdate(sql);
        if (executeUpdate == 0)
            System.out.println("Database created");
        sql = """
                create table cargo_vencimentos(
                    id int not null auto_increment,
                    cargo_id int not null,
                    vencimento_id int not null,
                    primary key (id),
                    foreign key (cargo_id) references cargo (id),
                    foreign key (vencimento_id) references vencimentos (id));
                """;
        st = mySQL.connection.createStatement();
        executeUpdate = st.executeUpdate(sql);
        if (executeUpdate == 0)
            System.out.println("Database created");
        sql = """
                create table pessoa_salario_consolidado(
                    id int not null auto_increment,
                    pessoa_id int not null,
                    nome_pessoa varchar(255) not null,
                    nome_cargo varchar(255) not null,
                    salario int not null,
                    primary key (id),
                    foreign key (pessoa_id) references pessoa(id));
                """;
        st = mySQL.connection.createStatement();
        executeUpdate = st.executeUpdate(sql);
        if (executeUpdate == 0)
            System.out.println("Database created");
    }

    /**
     * Function created to read file information and pass these information to mysql and to json file pessoa.json as well
     *
     * @param file this is the .xlsx file to read the sheets: Pessoa
     * @throws IOException  Exceptions that can be generated inside all the functions above when trying to read the sheets
     * @throws SQLException Exception that can be generated inside all the functions above when trying to insert sheets information into mysql
     */
    private void readSheetPessoas(File file) throws IOException, SQLException {
        FileInputStream fis = new FileInputStream(file);
        XSSFWorkbook workbook = new XSSFWorkbook(fis);
        XSSFSheet sheet = workbook.getSheetAt(0);
        List<Pessoa> pessoaList = new ArrayList<>();
        Pessoa pessoa;
        int id = -1;
        String nome = "";
        String cidade = "";
        String email = "";
        String cep = "";
        String endereco = "";
        String pais = "";
        String usuario = "";
        String telefone = "";
        //Date data_nascimento = null;
        Date data_nascimento = null;
        int cargo_id;
        Calendar c = Calendar.getInstance();
        int lastRowNum = sheet.getLastRowNum();
        int lastRowNumTenth = lastRowNum / 10;
        int lastRowNumTenthTenth = lastRowNumTenth / 10;
        //for (int i = 0; i <= 10; i++) {}
        int currentLine = 0;
        for (int i = 0; i <= lastRowNum; i++) {
            XSSFRow row = sheet.getRow(i);
            System.out.println("I: " + i);
            System.out.println("Current Line: " + currentLine);
            if (currentLine != i) {
                System.out.println("Erro na linha " + i);
                break;
            }
            if (row == null)
                break;
            for (int j = 0; j < row.getLastCellNum(); j++) {
                XSSFCell cell = row.getCell(j);
                switch (cell.getCellType()) {
                    case Cell.CELL_TYPE_STRING -> {
                        System.out.print(cell.getStringCellValue() + "\t");
                        if (0 < i) {
                            if (j == 1) {
                                nome = cell.getStringCellValue();
                            } else if (j == 2) {
                                cidade = cell.getStringCellValue();
                            } else if (j == 3) {
                                email = cell.getStringCellValue();
                            } else if (j == 4) {
                                cep = cell.getStringCellValue();
                            } else if (j == 5) {
                                endereco = cell.getStringCellValue();
                            } else if (j == 6) {
                                pais = cell.getStringCellValue();
                            } else if (j == 7) {
                                usuario = cell.getStringCellValue();
                            } else if (j == 8) {
                                telefone = cell.getStringCellValue();
                            } else if (j == 9) {
                                String data = cell.getStringCellValue();
                                String[] split = data.split("/");
                                int month = switch (Integer.parseInt(split[0])) {
                                    case 1 -> Calendar.JANUARY;
                                    case 2 -> Calendar.FEBRUARY;
                                    case 3 -> Calendar.MARCH;
                                    case 4 -> Calendar.APRIL;
                                    case 5 -> Calendar.MAY;
                                    case 6 -> Calendar.JUNE;
                                    case 7 -> Calendar.JULY;
                                    case 8 -> Calendar.AUGUST;
                                    case 9 -> Calendar.SEPTEMBER;
                                    case 10 -> Calendar.OCTOBER;
                                    case 11 -> Calendar.NOVEMBER;
                                    case 12 -> Calendar.DECEMBER;
                                    default ->
                                            throw new IllegalStateException("Unexpected value: " + Integer.parseInt(split[0]));
                                };
                                c.set(Integer.parseInt(split[2]), month, Integer.parseInt(split[1]));
                                //System.out.println("\nTime: " + c.getTime() + "\n");
                                //data_nascimento = new Date(Integer.parseInt(split[2]), month, Integer.parseInt(split[1]));
                                data_nascimento = new Date(c.getTimeInMillis());
                            }
                        }
                    }
                    case Cell.CELL_TYPE_NUMERIC -> {
                        if (0 < i) {
                            if (j == 0)
                                id = (int) cell.getNumericCellValue();
                            else if (j == 10) {
                                cargo_id = (int) cell.getNumericCellValue();
                                pessoa = new Pessoa(id, nome, cidade, email, cep, endereco, pais, usuario, telefone, data_nascimento, cargo_id);
                                pessoaList.add(pessoa);
                            }
                        }
                        if (DateUtil.isCellDateFormatted(cell)) {
                            System.out.print(cell.getDateCellValue() + "\t");
                        } else {
                            id = (int) cell.getNumericCellValue();
                            System.out.print(cell.getNumericCellValue() + "\t");
                        }
                    }
                    case Cell.CELL_TYPE_BOOLEAN -> System.out.print(cell.getBooleanCellValue() + "\t");
                    case Cell.CELL_TYPE_FORMULA -> System.out.print(cell.getCellFormula() + "\t");
                    //case Cell.CELL_TYPE_BLANK -> System.out.print("Cell is blank\t");
                    //case Cell.CELL_TYPE_ERROR -> System.out.print("Cell contains error\t");
                }
            }
            System.out.println();
            if (i == lastRowNumTenthTenth)
                lastRowNumTenthTenth += lastRowNumTenthTenth;
            /*if (i == lastRowNumTenthTenth) {
                Scanner scanner = new Scanner(System.in);
                int opcao = 0;
                while (opcao != 1 || opcao != 2) {
                    System.out.println("1 - Continuar");
                    System.out.println("2 - Sair");
                    System.out.print("Opcao: ");
                    opcao = scanner.nextInt();
                    switch (opcao) {
                        case 2-> bre
                    }
                }
            }*/
            currentLine++;
        }

        currentLine = 0;
        for (int i = 0; i < pessoaList.size(); i++) {
            if (currentLine == i)
                System.out.println(pessoaList.get(i));
            else {
                System.out.println("Erro na linha " + i);
                break;
            }
            currentLine++;
        }
        //pessoaList.forEach(System.out::println);


        MySQL mySQL = new MySQL("admin", "admin");
        mySQL.use("esig_group_recrutamento");
        Connection connection = mySQL.connection;
        PreparedStatement ps = connection.prepareStatement("INSERT INTO pessoa (nome, cidade, email, cep, endereco, pais, usuario, telefone, data_nascimento, cargo_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)");
        for (Pessoa pessoa1 : pessoaList) {
            ps.setString(1, pessoa1.getNome());
            ps.setString(2, pessoa1.getCidade());
            ps.setString(3, pessoa1.getEmail());
            ps.setString(4, pessoa1.getCep());
            ps.setString(5, pessoa1.getEndereco());
            ps.setString(6, pessoa1.getPais());
            ps.setString(7, pessoa1.getUsuario());
            ps.setString(8, pessoa1.getTelefone());
            ps.setDate(9, pessoa1.getData_nascimento());
            ps.setInt(10, pessoa1.getCargo_id());
            if (ps.executeUpdate() == 1)
                System.out.println(pessoa1);
            else
                System.out.println("Error");
        }

        Gson gson = new Gson();
        JsonArray ja = new JsonArray();
        JsonObject jo;
        for (Pessoa pessoa1 : pessoaList) {
            jo = pessoa1.toJson();
            ja.add(jo);
        }
        File fileFile = new File(getClass().getResource("/pessoa.json").getFile());
        FileWriter fw = new FileWriter(fileFile);
        fw.write(gson.toJson(ja));
        fw.close();

    }

    /**
     * Function created to read file information and pass these information to mysql and to json file car_vencimentos.json as well
     *
     * @param file this is the .xlsx file to read the sheets: Cargo_Vencimentos
     * @throws IOException  Exceptions that can be generated inside all the functions above when trying to read the sheets
     * @throws SQLException Exception that can be generated inside all the functions above when trying to insert sheets information into mysql
     */
    private void readSheetCargoVencimentos(File file) throws IOException, SQLException {
        FileInputStream fis = new FileInputStream(file);
        XSSFWorkbook workbook = new XSSFWorkbook(fis);
        XSSFSheet sheet = workbook.getSheetAt(3);
        List<CargoVencimento> cargoVencimentoList = new ArrayList<>();
        CargoVencimento cargoVencimento;
        int id = -1;
        int id_cargo = -1;
        int id_vencimento = -1;
        for (int i = 0; i <= sheet.getLastRowNum(); i++) {
            XSSFRow row = sheet.getRow(i);
            if (row == null)
                break;
            for (int j = 0; j < row.getLastCellNum(); j++) {
                XSSFCell cell = row.getCell(j);
                switch (cell.getCellType()) {
                    case Cell.CELL_TYPE_STRING -> {
                        System.out.print(cell.getStringCellValue() + "\t");
                    }
                    case Cell.CELL_TYPE_NUMERIC -> {
                        if (0 < i) {
                            switch (j) {
                                case 0 -> {
                                    id = (int) cell.getNumericCellValue();
                                    //System.out.print("Id: " + id);
                                }
                                case 1 -> id_cargo = (int) cell.getNumericCellValue();
                                case 2 -> {
                                    id_vencimento = (int) cell.getNumericCellValue();
                                    cargoVencimento = new CargoVencimento(id, id_cargo, id_vencimento);
                                    cargoVencimentoList.add(cargoVencimento);
                                }
                            }
                        }
                        if (DateUtil.isCellDateFormatted(cell)) {
                            System.out.print(cell.getDateCellValue() + "\t");
                        } else {
                            //id = (int) cell.getNumericCellValue();
                            System.out.print(cell.getNumericCellValue() + "\t");
                        }
                    }
                    case Cell.CELL_TYPE_BOOLEAN -> System.out.print(cell.getBooleanCellValue() + "\t");
                    case Cell.CELL_TYPE_FORMULA -> System.out.print(cell.getCellFormula() + "\t");
                    //case Cell.CELL_TYPE_BLANK -> System.out.print("Cell is blank\t");
                    //case Cell.CELL_TYPE_ERROR -> System.out.print("Cell contains error\t");
                }
            }
            System.out.println();
        }

        //cargoVencimentoList.forEach(System.out::println);
        MySQL mySQL = new MySQL("admin", "admin");
        mySQL.use("esig_group_recrutamento");
        Connection connection = mySQL.connection;
        PreparedStatement ps = connection.prepareStatement("INSERT INTO cargo_vencimentos (cargo_id, vencimento_id) VALUES (?, ?)");
        for (CargoVencimento cargoVencimento1 : cargoVencimentoList) {
            ps.setInt(1, cargoVencimento1.getCargo_id());
            ps.setInt(2, cargoVencimento1.getVencimento_id());
            if (ps.executeUpdate() == 1) {
                System.out.println("Done");
                System.out.println(cargoVencimento1);
            } else
                System.out.println("Error");
        }

        Gson gson = new Gson();
        JsonArray ja = new JsonArray();
        JsonObject jo;
        for (CargoVencimento cargoVencimento1 : cargoVencimentoList) {
            jo = cargoVencimento1.toJson();
            ja.add(jo);
        }
        File fileFile = new File(getClass().getResource("/cargo_vencimento.json").getFile());
        FileWriter fw = new FileWriter(fileFile);
        fw.write(gson.toJson(ja));
        fw.close();
    }

    /**
     * Function created to read file information and pass these information to mysql and to json file vencimentos.json as well
     *
     * @param file this is the .xlsx file to read the sheets: Vencimentos
     * @throws IOException  Exceptions that can be generated inside all the functions above when trying to read the sheets
     * @throws SQLException Exception that can be generated inside all the functions above when trying to insert sheets information into mysql
     */
    private void readSheetVencimentos(File file) throws IOException, SQLException {
        FileInputStream fis = new FileInputStream(file);
        XSSFWorkbook workbook = new XSSFWorkbook(fis);
        XSSFSheet sheet = workbook.getSheetAt(2);
        List<Vencimento> vencimentoList = new ArrayList<>();
        Vencimento vencimento;
        int id = -1;
        String descricao = "";
        int valor = -1;
        VencimentoType tipo;
        //boolean isId = false;
        for (int i = 0; i <= sheet.getLastRowNum(); i++) {
            XSSFRow row = sheet.getRow(i);
            if (row == null)
                break;
            //System.out.println("PhysicalNumberOfCells: " + row.getPhysicalNumberOfCells());
            for (int j = 0; j < row.getLastCellNum(); j++) {
                XSSFCell cell = row.getCell(j);
                switch (cell.getCellType()) {
                    case Cell.CELL_TYPE_STRING -> {
                        if (0 < i && j == 1) {
                            descricao = cell.getStringCellValue();
                        } else if (0 < i && j == 3) {
                            tipo = switch (cell.getStringCellValue()) {
                                case "CREDITO" -> VencimentoType.CREDITO;
                                case "DEBITO" -> VencimentoType.DEBITO;
                                default ->
                                        throw new IllegalStateException("Unexpected value: " + cell.getStringCellValue());
                            };
                            vencimento = new Vencimento(id, descricao, valor, tipo);
                            vencimentoList.add(vencimento);
                        }
                        System.out.print(cell.getStringCellValue() + "\t");
                    }
                    case Cell.CELL_TYPE_NUMERIC -> {
                        if (0 < i && j == 0) {
                            id = (int) cell.getNumericCellValue();
                        } else if (0 < i && j == 2) {
                            valor = (int) cell.getNumericCellValue();
                        }
                        if (DateUtil.isCellDateFormatted(cell)) {
                            System.out.print(cell.getDateCellValue() + "\t");
                        } else {
                            id = (int) cell.getNumericCellValue();
                            System.out.print(cell.getNumericCellValue() + "\t");
                        }
                    }
                    case Cell.CELL_TYPE_BOOLEAN -> System.out.print(cell.getBooleanCellValue() + "\t");
                    case Cell.CELL_TYPE_FORMULA -> System.out.print(cell.getCellFormula() + "\t");
                    //case Cell.CELL_TYPE_BLANK -> System.out.print("Cell is blank\t");
                    //case Cell.CELL_TYPE_ERROR -> System.out.print("Cell contains error\t");
                }
            }
            System.out.println();
        }

        MySQL mySQL = new MySQL("admin", "admin");
        mySQL.use("esig_group_recrutamento");
        Connection connection = mySQL.connection;
        PreparedStatement ps = connection.prepareStatement("INSERT INTO vencimentos (descricao, valor, tipo) VALUES (?, ?, ?)");
        for (Vencimento vencimento1 : vencimentoList) {
            ps.setString(1, vencimento1.getDescricao());
            ps.setInt(2, vencimento1.getValor());
            ps.setString(3, vencimento1.getTipo().toString());
            if (ps.executeUpdate() == 1)
                System.out.println("Done");
            else
                System.out.println("Error");
        }

        vencimentoList.forEach(System.out::println);
        Gson gson = new Gson();
        JsonArray ja = new JsonArray();
        JsonObject jo;
        for (Vencimento vencimento1 : vencimentoList) {
            jo = vencimento1.toJson();
            ja.add(jo);
        }
        File fileFile = new File(getClass().getResource("/vencimento.json").getFile());
        FileWriter fw = new FileWriter(fileFile);
        fw.write(gson.toJson(ja));
        fw.close();
    }

    /**
     * Function created to read file information and pass these information to mysql and to json file cargo.json as well
     *
     * @param file this is the .xlsx file to read the sheets: Cargo
     * @throws IOException  Exceptions that can be generated inside all the functions above when trying to read the sheets
     * @throws SQLException Exception that can be generated inside all the functions above when trying to insert sheets information into mysql
     */
    private void readSheetCargo(File file) throws IOException, SQLException {
        FileInputStream fis = new FileInputStream(file);
        XSSFWorkbook workbook = new XSSFWorkbook(fis);
        XSSFSheet sheet = workbook.getSheetAt(1);
        List<Cargo> cargoList = new ArrayList<>();
        Cargo cargo;
        int id = -1;
        //boolean isId = false;
        for (int i = 0; i < sheet.getLastRowNum(); i++) {
            XSSFRow row = sheet.getRow(i);
            if (row == null)
                break;
            //System.out.println("PhysicalNumberOfCells: " + row.getPhysicalNumberOfCells());
            for (int j = 0; j < row.getLastCellNum(); j++) {
                XSSFCell cell = row.getCell(j);
                switch (cell.getCellType()) {
                    case Cell.CELL_TYPE_STRING -> {
                        if (!cell.getStringCellValue().equals("ID") && i != 0) {
                            cargo = new Cargo(id, cell.getStringCellValue());
                            cargoList.add(cargo);
                        }
                        System.out.print(cell.getStringCellValue() + "\t");
                    }
                    case Cell.CELL_TYPE_NUMERIC -> {
                        if (DateUtil.isCellDateFormatted(cell)) {
                            System.out.print(cell.getDateCellValue() + "\t");
                        } else {
                            id = (int) cell.getNumericCellValue();
                            System.out.print(cell.getNumericCellValue() + "\t");
                        }
                    }
                    case Cell.CELL_TYPE_BOOLEAN -> System.out.print(cell.getBooleanCellValue() + "\t");
                    case Cell.CELL_TYPE_FORMULA -> System.out.print(cell.getCellFormula() + "\t");
                    //case Cell.CELL_TYPE_BLANK -> System.out.print("Cell is blank\t");
                    //case Cell.CELL_TYPE_ERROR -> System.out.print("Cell contains error\t");
                }
            }
            System.out.println();
        }

        MySQL mySQL = new MySQL("admin", "admin");
        mySQL.use("esig_group_recrutamento");
        Connection connection = mySQL.connection;
        PreparedStatement ps = connection.prepareStatement("INSERT INTO cargo (nome) VALUES (?)");
        for (Cargo cargo1 : cargoList) {
            ps.setString(1, cargo1.getNome());
            if (ps.executeUpdate() == 1)
                System.out.println("Done");
            else
                System.out.println("Error");
        }

        cargoList.forEach(System.out::println);
        Gson gson = new Gson();
        JsonArray ja = new JsonArray();
        JsonObject jo;
        for (Cargo cargo1 : cargoList) {
            jo = cargo1.toJson();
            ja.add(jo);
        }
        File fileFile = new File(getClass().getResource("/cargo.json").getFile());
        FileWriter fw = new FileWriter(fileFile);
        fw.write(gson.toJson(ja));
        fw.close();
    }

    /**
     * Function main, the entry point of the application
     * <p>
     * Here We have a JFileChooser from javax swing class so you have chosen the correct formatted file, and If in the open dialog you choose correctly the file, this function will call the constructor of the class passing as argument this file
     *
     * @param args Default main argument. E.g.: It's not used in any moment
     * @throws IOException  Exception that is thrown by the Main constructor if in any moment the chosen file can no more be able to be read in any function
     * @throws SQLException Exception that is thrown by the Main constructor if in any moment the mysql is no more able to receive sql instructions for any reason
     */
    public static void main(String[] args) throws SQLException, IOException {
        JFileChooser jfc = new JFileChooser();
        int i = jfc.showOpenDialog(null);
        System.out.println(i);
        if (i == JFileChooser.APPROVE_OPTION) {
            File file = jfc.getSelectedFile();
            new XlsxReader(file);
        }
    }

}