# Banking Application with REST API and GraphQL Wrapper

## Project Structure
```
src/
├── main/
│   ├── java/
│   │   └── com/
│   │       └── banking/
│   │           ├── BankingApplication.java
│   │           ├── model/
│   │           │   ├── Customer.java
│   │           │   ├── Account.java
│   │           │   └── Transaction.java
│   │           ├── repository/
│   │           │   ├── CustomerRepository.java
│   │           │   ├── AccountRepository.java
│   │           │   └── TransactionRepository.java
│   │           ├── service/
│   │           │   ├── CustomerService.java
│   │           │   ├── AccountService.java
│   │           │   └── TransactionService.java
│   │           ├── controller/
│   │           │   ├── CustomerController.java
│   │           │   ├── AccountController.java
│   │           │   └── TransactionController.java
│   │           └── graphql/
│   │               ├── GraphQLController.java
│   │               ├── dataloader/
│   │               │   ├── AccountDataLoader.java
│   │               │   └── TransactionDataLoader.java
│   │               └── resolver/
│   │                   ├── CustomerResolver.java
│   │                   ├── AccountResolver.java
│   │                   └── TransactionResolver.java
│   └── resources/
│       ├── application.yml
│       └── schema.graphqls
```

## pom.xml
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.0</version>
        <relativePath/>
    </parent>

    <groupId>com.banking</groupId>
    <artifactId>banking-api</artifactId>
    <version>1.0.0</version>
    <name>Banking API with GraphQL</name>

    <properties>
        <java.version>17</java.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-graphql</artifactId>
        </dependency>
        <dependency>
            <groupId>com.h2database</groupId>
            <artifactId>h2</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

## Main Application Class
```java
// src/main/java/com/banking/BankingApplication.java
package com.banking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BankingApplication {
    public static void main(String[] args) {
        SpringApplication.run(BankingApplication.class, args);
    }
}
```

## Model Classes

### Customer.java
```java
package com.banking.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "customers")
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String firstName;

    @NotBlank
    @Column(nullable = false)
    private String lastName;

    @Email
    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String phoneNumber;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Account> accounts;

    // Constructors
    public Customer() {
        this.createdAt = LocalDateTime.now();
    }

    public Customer(String firstName, String lastName, String email, String phoneNumber) {
        this();
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phoneNumber = phoneNumber;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public List<Account> getAccounts() { return accounts; }
    public void setAccounts(List<Account> accounts) { this.accounts = accounts; }
}
```

### Account.java
```java
package com.banking.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "accounts")
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String accountNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountType accountType;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @OneToMany(mappedBy = "account", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Transaction> transactions;

    public enum AccountType {
        SAVINGS, CHECKING, CREDIT
    }

    // Constructors
    public Account() {
        this.createdAt = LocalDateTime.now();
        this.balance = BigDecimal.ZERO;
    }

    public Account(String accountNumber, AccountType accountType, Customer customer) {
        this();
        this.accountNumber = accountNumber;
        this.accountType = accountType;
        this.customer = customer;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }

    public AccountType getAccountType() { return accountType; }
    public void setAccountType(AccountType accountType) { this.accountType = accountType; }

    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }

    public List<Transaction> getTransactions() { return transactions; }
    public void setTransactions(List<Transaction> transactions) { this.transactions = transactions; }
}
```

### Transaction.java
```java
package com.banking.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType type;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    public enum TransactionType {
        DEBIT, CREDIT, TRANSFER
    }

    // Constructors
    public Transaction() {
        this.timestamp = LocalDateTime.now();
    }

    public Transaction(BigDecimal amount, TransactionType type, String description, Account account) {
        this();
        this.amount = amount;
        this.type = type;
        this.description = description;
        this.account = account;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public TransactionType getType() { return type; }
    public void setType(TransactionType type) { this.type = type; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public Account getAccount() { return account; }
    public void setAccount(Account account) { this.account = account; }
}
```

## Repository Classes

### CustomerRepository.java
```java
package com.banking.repository;

import com.banking.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    Optional<Customer> findByEmail(String email);
    
    @Query("SELECT c FROM Customer c WHERE c.firstName LIKE %:name% OR c.lastName LIKE %:name%")
    List<Customer> findByNameContaining(@Param("name") String name);
    
    // For GraphQL DataLoader batching
    @Query("SELECT c FROM Customer c WHERE c.id IN :ids")
    List<Customer> findByIdIn(@Param("ids") List<Long> ids);
}
```

### AccountRepository.java
```java
package com.banking.repository;

import com.banking.model.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {
    Optional<Account> findByAccountNumber(String accountNumber);
    List<Account> findByCustomerId(Long customerId);
    
    // For GraphQL DataLoader batching
    @Query("SELECT a FROM Account a WHERE a.customer.id IN :customerIds")
    List<Account> findByCustomerIdIn(@Param("customerIds") List<Long> customerIds);
    
    @Query("SELECT a FROM Account a WHERE a.id IN :ids")
    List<Account> findByIdIn(@Param("ids") List<Long> ids);
}
```

### TransactionRepository.java
```java
package com.banking.repository;

import com.banking.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByAccountIdOrderByTimestampDesc(Long accountId);
    
    // For GraphQL DataLoader batching
    @Query("SELECT t FROM Transaction t WHERE t.account.id IN :accountIds ORDER BY t.timestamp DESC")
    List<Transaction> findByAccountIdIn(@Param("accountIds") List<Long> accountIds);
    
    @Query("SELECT t FROM Transaction t WHERE t.id IN :ids")
    List<Transaction> findByIdIn(@Param("ids") List<Long> ids);
}
```

## Service Classes

### CustomerService.java
```java
package com.banking.service;

import com.banking.model.Customer;
import com.banking.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CustomerService {
    
    @Autowired
    private CustomerRepository customerRepository;

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public Optional<Customer> getCustomerById(Long id) {
        return customerRepository.findById(id);
    }

    public Optional<Customer> getCustomerByEmail(String email) {
        return customerRepository.findByEmail(email);
    }

    public List<Customer> searchCustomersByName(String name) {
        return customerRepository.findByNameContaining(name);
    }

    public Customer createCustomer(Customer customer) {
        return customerRepository.save(customer);
    }

    public Customer updateCustomer(Long id, Customer customerDetails) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found with id: " + id));
        
        customer.setFirstName(customerDetails.getFirstName());
        customer.setLastName(customerDetails.getLastName());
        customer.setEmail(customerDetails.getEmail());
        customer.setPhoneNumber(customerDetails.getPhoneNumber());
        
        return customerRepository.save(customer);
    }

    public void deleteCustomer(Long id) {
        customerRepository.deleteById(id);
    }

    // For GraphQL DataLoader
    public List<Customer> getCustomersByIds(List<Long> ids) {
        return customerRepository.findByIdIn(ids);
    }
}
```

### AccountService.java
```java
package com.banking.service;

import com.banking.model.Account;
import com.banking.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AccountService {
    
    @Autowired
    private AccountRepository accountRepository;

    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    public Optional<Account> getAccountById(Long id) {
        return accountRepository.findById(id);
    }

    public Optional<Account> getAccountByNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber);
    }

    public List<Account> getAccountsByCustomerId(Long customerId) {
        return accountRepository.findByCustomerId(customerId);
    }

    public Account createAccount(Account account) {
        return accountRepository.save(account);
    }

    public Account updateAccount(Long id, Account accountDetails) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found with id: " + id));
        
        account.setAccountType(accountDetails.getAccountType());
        account.setBalance(accountDetails.getBalance());
        
        return accountRepository.save(account);
    }

    public void deleteAccount(Long id) {
        accountRepository.deleteById(id);
    }

    // For GraphQL DataLoader
    public List<Account> getAccountsByCustomerIds(List<Long> customerIds) {
        return accountRepository.findByCustomerIdIn(customerIds);
    }

    public List<Account> getAccountsByIds(List<Long> ids) {
        return accountRepository.findByIdIn(ids);
    }
}
```

### TransactionService.java
```java
package com.banking.service;

import com.banking.model.Transaction;
import com.banking.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TransactionService {
    
    @Autowired
    private TransactionRepository transactionRepository;

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    public Optional<Transaction> getTransactionById(Long id) {
        return transactionRepository.findById(id);
    }

    public List<Transaction> getTransactionsByAccountId(Long accountId) {
        return transactionRepository.findByAccountIdOrderByTimestampDesc(accountId);
    }

    public Transaction createTransaction(Transaction transaction) {
        return transactionRepository.save(transaction);
    }

    public Transaction updateTransaction(Long id, Transaction transactionDetails) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found with id: " + id));
        
        transaction.setAmount(transactionDetails.getAmount());
        transaction.setType(transactionDetails.getType());
        transaction.setDescription(transactionDetails.getDescription());
        
        return transactionRepository.save(transaction);
    }

    public void deleteTransaction(Long id) {
        transactionRepository.deleteById(id);
    }

    // For GraphQL DataLoader
    public List<Transaction> getTransactionsByAccountIds(List<Long> accountIds) {
        return transactionRepository.findByAccountIdIn(accountIds);
    }

    public List<Transaction> getTransactionsByIds(List<Long> ids) {
        return transactionRepository.findByIdIn(ids);
    }
}
```

## REST Controllers

### CustomerController.java
```java
package com.banking.controller;

import com.banking.model.Customer;
import com.banking.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
@CrossOrigin(origins = "*")
public class CustomerController {
    
    @Autowired
    private CustomerService customerService;

    @GetMapping
    public List<Customer> getAllCustomers() {
        return customerService.getAllCustomers();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Customer> getCustomerById(@PathVariable Long id) {
        return customerService.getCustomerById(id)
                .map(customer -> ResponseEntity.ok().body(customer))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/search")
    public List<Customer> searchCustomers(@RequestParam String name) {
        return customerService.searchCustomersByName(name);
    }

    @PostMapping
    public ResponseEntity<Customer> createCustomer(@Valid @RequestBody Customer customer) {
        Customer createdCustomer = customerService.createCustomer(customer);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdCustomer);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Customer> updateCustomer(@PathVariable Long id, 
                                                  @Valid @RequestBody Customer customerDetails) {
        try {
            Customer updatedCustomer = customerService.updateCustomer(id, customerDetails);
            return ResponseEntity.ok(updatedCustomer);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(@PathVariable Long id) {
        customerService.deleteCustomer(id);
        return ResponseEntity.noContent().build();
    }
}
```

### AccountController.java
```java
package com.banking.controller;

import com.banking.model.Account;
import com.banking.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@CrossOrigin(origins = "*")
public class AccountController {
    
    @Autowired
    private AccountService accountService;

    @GetMapping
    public List<Account> getAllAccounts() {
        return accountService.getAllAccounts();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Account> getAccountById(@PathVariable Long id) {
        return accountService.getAccountById(id)
                .map(account -> ResponseEntity.ok().body(account))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/customer/{customerId}")
    public List<Account> getAccountsByCustomerId(@PathVariable Long customerId) {
        return accountService.getAccountsByCustomerId(customerId);
    }

    @PostMapping
    public ResponseEntity<Account> createAccount(@Valid @RequestBody Account account) {
        Account createdAccount = accountService.createAccount(account);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdAccount);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Account> updateAccount(@PathVariable Long id, 
                                               @Valid @RequestBody Account accountDetails) {
        try {
            Account updatedAccount = accountService.updateAccount(id, accountDetails);
            return ResponseEntity.ok(updatedAccount);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAccount(@PathVariable Long id) {
        accountService.deleteAccount(id);
        return ResponseEntity.noContent().build();
    }
}
```

### TransactionController.java
```java
package com.banking.controller;

import com.banking.model.Transaction;
import com.banking.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@CrossOrigin(origins = "*")
public class TransactionController {
    
    @Autowired
    private TransactionService transactionService;

    @GetMapping
    public List<Transaction> getAllTransactions() {
        return transactionService.getAllTransactions();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Transaction> getTransactionById(@PathVariable Long id) {
        return transactionService.getTransactionById(id)
                .map(transaction -> ResponseEntity.ok().body(transaction))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/account/{accountId}")
    public List<Transaction> getTransactionsByAccountId(@PathVariable Long accountId) {
        return transactionService.getTransactionsByAccountId(accountId);
    }

    @PostMapping
    public ResponseEntity<Transaction> createTransaction(@Valid @RequestBody Transaction transaction) {
        Transaction createdTransaction = transactionService.createTransaction(transaction);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdTransaction);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Transaction> updateTransaction(@PathVariable Long id, 
                                                       @Valid @RequestBody Transaction transactionDetails) {
        try {
            Transaction updatedTransaction = transactionService.updateTransaction(id, transactionDetails);
            return ResponseEntity.ok(updatedTransaction);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTransaction(@PathVariable Long id) {
        transactionService.deleteTransaction(id);
        return ResponseEntity.noContent().build();
    }
}
```

## GraphQL Schema
```graphql
# src/main/resources/schema.graphqls
scalar LocalDateTime
scalar BigDecimal

type Query {
    customers: [Customer!]!
    customer(id: ID!): Customer
    customerByEmail(email: String!): Customer
    searchCustomers(name: String!): [Customer!]!
    
    accounts: [Account!]!
    account(id: ID!): Account
    accountByNumber(accountNumber: String!): Account
    accountsByCustomer(customerId: ID!): [Account!]!
    
    transactions: [Transaction!]!
    transaction(id: ID!): Transaction
    transactionsByAccount(accountId: ID!): [Transaction!]!
}

type Mutation {
    createCustomer(input: CustomerInput!): Customer!
    updateCustomer(id: ID!, input: CustomerInput!): Customer!
    deleteCustomer(id: ID!): Boolean!
    
    createAccount(input: AccountInput!): Account!
    updateAccount(id: ID!, input: AccountInput!): Account!
    deleteAccount(id: ID!): Boolean!
    
    createTransaction(input: TransactionInput!): Transaction!
    updateTransaction(id: ID!, input: TransactionInput!): Transaction!
    deleteTransaction(id: ID!): Boolean!
}

type Customer {
    id: ID!
    firstName: String!
    lastName: String!
    email: String!
    phoneNumber: String!
    createdAt: LocalDateTime!
    accounts: [Account!]!
}

type Account {
    id: ID!
    accountNumber: String!
    accountType: AccountType!
    balance: BigDecimal!
    createdAt: LocalDateTime!
    customer: Customer!
    transactions: [Transaction!]!
}

type Transaction {
    id: ID!
    amount: BigDecimal!
    type: TransactionType!
    description: String!
    timestamp: LocalDateTime!
    account: Account!
}

enum AccountType {
    SAVINGS
    CHECKING
    CREDIT
}

enum TransactionType {
    DEBIT
    CREDIT
    TRANSFER
}

input CustomerInput {
    firstName: String!
    lastName: String!
    email: String!
    phoneNumber: String!
}

input AccountInput {
    accountNumber: String!
    accountType: AccountType!
    balance: BigDecimal
    customerId: ID!
}

input TransactionInput {
    amount: BigDecimal!
    type: TransactionType!
    description: String!
    accountId: ID!
}
```

## GraphQL DataLoaders

### AccountDataLoader.java
```java
package com.banking.graphql.dataloader;

import com.banking.model.Account;
import com.banking.service.AccountService;
import org.dataloader.DataLoader;
import org.dataloader.DataLoaderFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Component
public class AccountDataLoader {
    
    @Autowired
    private AccountService accountService;

    public DataLoader<Long, List<Account>> createAccountsByCustomerIdLoader() {
        return DataLoaderFactory.newDataLoader(customerIds -> {
            return CompletableFuture.supplyAsync(() -> {
                List<Account> accounts = accountService.getAccountsByCustomerIds(customerIds);
                Map<Long, List<Account>> accountsMap = accounts.stream()
                    .collect(Collectors.groupingBy(account -> account.getCustomer().getId()));
                
                return customerIds.stream()
                    .map(customerId -> accountsMap.getOrDefault(customerId, List.of()))
                    .collect(Collectors.toList());
            });
        });
    }
    
    public DataLoader<Long, Account> createAccountByIdLoader() {
        return DataLoaderFactory.newDataLoader(accountIds -> {
            return CompletableFuture.supplyAsync(() -> {
                List<Account> accounts = accountService.getAccountsByIds(accountIds);
                Map<Long, Account> accountsMap = accounts.stream()
                    .collect(Collectors.toMap(Account::getId, account -> account));
                
                return accountIds.stream()
                    .map(accountsMap::get)
                    .collect(Collectors.toList());
            });
        });
    }
}
```

### TransactionDataLoader.java
```java
package com.banking.graphql.dataloader;

import com.banking.model.Transaction;
import com.banking.service.TransactionService;
import org.dataloader.DataLoader;
import org.dataloader.DataLoaderFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Component
public class TransactionDataLoader {
    
    @Autowired
    private TransactionService transactionService;

    public DataLoader<Long, List<Transaction>> createTransactionsByAccountIdLoader() {
        return DataLoaderFactory.newDataLoader(accountIds -> {
            return CompletableFuture.supplyAsync(() -> {
                List<Transaction> transactions = transactionService.getTransactionsByAccountIds(accountIds);
                Map<Long, List<Transaction>> transactionsMap = transactions.stream()
                    .collect(Collectors.groupingBy(transaction -> transaction.getAccount().getId()));
                
                return accountIds.stream()
                    .map(accountId -> transactionsMap.getOrDefault(accountId, List.of()))
                    .collect(Collectors.toList());
            });
        });
    }
}
```

## GraphQL Resolvers

### CustomerResolver.java
```java
package com.banking.graphql.resolver;

import com.banking.model.Account;
import com.banking.model.Customer;
import org.dataloader.DataLoader;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.graphql.execution.DataLoaderRegistry;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Component
public class CustomerResolver {

    @SchemaMapping(typeName = "Customer", field = "accounts")
    public CompletableFuture<List<Account>> accounts(Customer customer, DataLoaderRegistry dataLoaderRegistry) {
        DataLoader<Long, List<Account>> dataLoader = dataLoaderRegistry.getDataLoader("accountsByCustomerId");
        return dataLoader.load(customer.getId());
    }
}
```

### AccountResolver.java
```java
package com.banking.graphql.resolver;

import com.banking.model.Account;
import com.banking.model.Customer;
import com.banking.model.Transaction;
import com.banking.service.CustomerService;
import org.dataloader.DataLoader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.graphql.execution.DataLoaderRegistry;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Component
public class AccountResolver {
    
    @Autowired
    private CustomerService customerService;

    @SchemaMapping(typeName = "Account", field = "customer")
    public Customer customer(Account account) {
        // Since we're using lazy loading, this will be fetched when needed
        // In a real-world scenario, you might want to use a DataLoader here too
        return account.getCustomer();
    }

    @SchemaMapping(typeName = "Account", field = "transactions")
    public CompletableFuture<List<Transaction>> transactions(Account account, DataLoaderRegistry dataLoaderRegistry) {
        DataLoader<Long, List<Transaction>> dataLoader = dataLoaderRegistry.getDataLoader("transactionsByAccountId");
        return dataLoader.load(account.getId());
    }
}
```

### TransactionResolver.java
```java
package com.banking.graphql.resolver;

import com.banking.model.Account;
import com.banking.model.Transaction;
import org.dataloader.DataLoader;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.graphql.execution.DataLoaderRegistry;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
public class TransactionResolver {

    @SchemaMapping(typeName = "Transaction", field = "account")
    public CompletableFuture<Account> account(Transaction transaction, DataLoaderRegistry dataLoaderRegistry) {
        DataLoader<Long, Account> dataLoader = dataLoaderRegistry.getDataLoader("accountById");
        return dataLoader.load(transaction.getAccount().getId());
    }
}
```

## GraphQL Controller
```java
package com.banking.graphql;

import com.banking.model.Account;
import com.banking.model.Customer;
import com.banking.model.Transaction;
import com.banking.service.AccountService;
import com.banking.service.CustomerService;
import com.banking.service.TransactionService;
import com.banking.graphql.dataloader.AccountDataLoader;
import com.banking.graphql.dataloader.TransactionDataLoader;
import org.dataloader.DataLoaderRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.execution.DataLoaderRegistry;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.Map;

@Controller
public class GraphQLController {
    
    @Autowired
    private CustomerService customerService;
    
    @Autowired
    private AccountService accountService;
    
    @Autowired
    private TransactionService transactionService;
    
    @Autowired
    private AccountDataLoader accountDataLoader;
    
    @Autowired
    private TransactionDataLoader transactionDataLoader;

    // Query mappings
    @QueryMapping
    public List<Customer> customers() {
        return customerService.getAllCustomers();
    }

    @QueryMapping
    public Customer customer(@Argument Long id) {
        return customerService.getCustomerById(id).orElse(null);
    }

    @QueryMapping
    public Customer customerByEmail(@Argument String email) {
        return customerService.getCustomerByEmail(email).orElse(null);
    }

    @QueryMapping
    public List<Customer> searchCustomers(@Argument String name) {
        return customerService.searchCustomersByName(name);
    }

    @QueryMapping
    public List<Account> accounts() {
        return accountService.getAllAccounts();
    }

    @QueryMapping
    public Account account(@Argument Long id) {
        return accountService.getAccountById(id).orElse(null);
    }

    @QueryMapping
    public Account accountByNumber(@Argument String accountNumber) {
        return accountService.getAccountByNumber(accountNumber).orElse(null);
    }

    @QueryMapping
    public List<Account> accountsByCustomer(@Argument Long customerId) {
        return accountService.getAccountsByCustomerId(customerId);
    }

    @QueryMapping
    public List<Transaction> transactions() {
        return transactionService.getAllTransactions();
    }

    @QueryMapping
    public Transaction transaction(@Argument Long id) {
        return transactionService.getTransactionById(id).orElse(null);
    }

    @QueryMapping
    public List<Transaction> transactionsByAccount(@Argument Long accountId) {
        return transactionService.getTransactionsByAccountId(accountId);
    }

    // Mutation mappings
    @MutationMapping
    public Customer createCustomer(@Argument Map<String, Object> input) {
        Customer customer = new Customer(
            (String) input.get("firstName"),
            (String) input.get("lastName"),
            (String) input.get("email"),
            (String) input.get("phoneNumber")
        );
        return customerService.createCustomer(customer);
    }

    @MutationMapping
    public Customer updateCustomer(@Argument Long id, @Argument Map<String, Object> input) {
        Customer customerDetails = new Customer(
            (String) input.get("firstName"),
            (String) input.get("lastName"),
            (String) input.get("email"),
            (String) input.get("phoneNumber")
        );
        return customerService.updateCustomer(id, customerDetails);
    }

    @MutationMapping
    public Boolean deleteCustomer(@Argument Long id) {
        try {
            customerService.deleteCustomer(id);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @MutationMapping
    public Account createAccount(@Argument Map<String, Object> input) {
        Long customerId = Long.parseLong((String) input.get("customerId"));
        Customer customer = customerService.getCustomerById(customerId).orElse(null);
        
        if (customer == null) {
            throw new RuntimeException("Customer not found");
        }
        
        Account account = new Account(
            (String) input.get("accountNumber"),
            Account.AccountType.valueOf((String) input.get("accountType")),
            customer
        );
        
        if (input.get("balance") != null) {
            account.setBalance(new java.math.BigDecimal((String) input.get("balance")));
        }
        
        return accountService.createAccount(account);
    }

    @MutationMapping
    public Account updateAccount(@Argument Long id, @Argument Map<String, Object> input) {
        Account accountDetails = new Account();
        accountDetails.setAccountType(Account.AccountType.valueOf((String) input.get("accountType")));
        
        if (input.get("balance") != null) {
            accountDetails.setBalance(new java.math.BigDecimal((String) input.get("balance")));
        }
        
        return accountService.updateAccount(id, accountDetails);
    }

    @MutationMapping
    public Boolean deleteAccount(@Argument Long id) {
        try {
            accountService.deleteAccount(id);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @MutationMapping
    public Transaction createTransaction(@Argument Map<String, Object> input) {
        Long accountId = Long.parseLong((String) input.get("accountId"));
        Account account = accountService.getAccountById(accountId).orElse(null);
        
        if (account == null) {
            throw new RuntimeException("Account not found");
        }
        
        Transaction transaction = new Transaction(
            new java.math.BigDecimal((String) input.get("amount")),
            Transaction.TransactionType.valueOf((String) input.get("type")),
            (String) input.get("description"),
            account
        );
        
        return transactionService.createTransaction(transaction);
    }

    @MutationMapping
    public Transaction updateTransaction(@Argument Long id, @Argument Map<String, Object> input) {
        Transaction transactionDetails = new Transaction();
        transactionDetails.setAmount(new java.math.BigDecimal((String) input.get("amount")));
        transactionDetails.setType(Transaction.TransactionType.valueOf((String) input.get("type")));
        transactionDetails.setDescription((String) input.get("description"));
        
        return transactionService.updateTransaction(id, transactionDetails);
    }

    @MutationMapping
    public Boolean deleteTransaction(@Argument Long id) {
        try {
            transactionService.deleteTransaction(id);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
```

## DataLoader Configuration
```java
package com.banking.graphql;

import com.banking.graphql.dataloader.AccountDataLoader;
import com.banking.graphql.dataloader.TransactionDataLoader;
import org.dataloader.DataLoaderRegistry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.graphql.GraphQlWebMvcConfigurer;
import org.springframework.context.annotation.Configuration;
import org.springframework.graphql.execution.DataLoaderRegistrar;
import org.springframework.web.servlet.function.ServerRequest;

@Configuration
public class GraphQLDataLoaderConfig implements GraphQlWebMvcConfigurer {

    @Autowired
    private AccountDataLoader accountDataLoader;
    
    @Autowired
    private TransactionDataLoader transactionDataLoader;

    @Override
    public void configureDataLoaderRegistrar(DataLoaderRegistrar registrar) {
        registrar.forTypeName("Query")
            .withDataLoader("accountsByCustomerId", accountDataLoader::createAccountsByCustomerIdLoader)
            .withDataLoader("accountById", accountDataLoader::createAccountByIdLoader)
            .withDataLoader("transactionsByAccountId", transactionDataLoader::createTransactionsByAccountIdLoader);
    }
}
```

## Configuration Files

### application.yml
```yaml
# src/main/resources/application.yml
spring:
  application:
    name: banking-api
  
  datasource:
    url: jdbc:h2:mem:bankingdb
    driverClassName: org.h2.Driver
    username: sa
    password: password
    
  h2:
    console:
      enabled: true
      path: /h2-console
      
  jpa:
    database-platform: org.hibernate.dialect.H2Dialect
    hibernate:
      ddl-auto: create-drop
    show-sql: true
    properties:
      hibernate:
        format_sql: true
        
  graphql:
    graphiql:
      enabled: true
      path: /graphiql
    path: /graphql
    
server:
  port: 8080
  
logging:
  level:
    com.banking: DEBUG
    org.springframework.graphql: DEBUG
```

## Sample Data Initialization
```java
package com.banking.config;

import com.banking.model.Account;
import com.banking.model.Customer;
import com.banking.model.Transaction;
import com.banking.service.AccountService;
import com.banking.service.CustomerService;
import com.banking.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private CustomerService customerService;
    
    @Autowired
    private AccountService accountService;
    
    @Autowired
    private TransactionService transactionService;

    @Override
    public void run(String... args) throws Exception {
        // Create sample customers
        Customer customer1 = new Customer("John", "Doe", "john.doe@email.com", "+1234567890");
        Customer customer2 = new Customer("Jane", "Smith", "jane.smith@email.com", "+0987654321");
        
        customer1 = customerService.createCustomer(customer1);
        customer2 = customerService.createCustomer(customer2);

        // Create sample accounts
        Account account1 = new Account("ACC001", Account.AccountType.SAVINGS, customer1);
        account1.setBalance(new BigDecimal("5000.00"));
        
        Account account2 = new Account("ACC002", Account.AccountType.CHECKING, customer1);
        account2.setBalance(new BigDecimal("2500.00"));
        
        Account account3 = new Account("ACC003", Account.AccountType.SAVINGS, customer2);
        account3.setBalance(new BigDecimal("7500.00"));
        
        account1 = accountService.createAccount(account1);
        account2 = accountService.createAccount(account2);
        account3 = accountService.createAccount(account3);

        // Create sample transactions
        Transaction transaction1 = new Transaction(
            new BigDecimal("1000.00"), 
            Transaction.TransactionType.CREDIT, 
            "Salary deposit", 
            account1
        );
        
        Transaction transaction2 = new Transaction(
            new BigDecimal("250.00"), 
            Transaction.TransactionType.DEBIT, 
            "Grocery shopping", 
            account1
        );
        
        Transaction transaction3 = new Transaction(
            new BigDecimal("500.00"), 
            Transaction.TransactionType.CREDIT, 
            "Bonus payment", 
            account2
        );
        
        transactionService.createTransaction(transaction1);
        transactionService.createTransaction(transaction2);
        transactionService.createTransaction(transaction3);
    }
}
```

## Usage Examples

### REST API Examples
```bash
# Get all customers
GET http://localhost:8080/api/customers

# Get customer by ID
GET http://localhost:8080/api/customers/1

# Create new customer
POST http://localhost:8080/api/customers
{
  "firstName": "Alice",
  "lastName": "Johnson",
  "email": "alice.johnson@email.com",
  "phoneNumber": "+1122334455"
}

# Get accounts for customer
GET http://localhost:8080/api/accounts/customer/1

# Get transactions for account
GET http://localhost:8080/api/transactions/account/1
```

### GraphQL Query Examples
```graphql
# Query customer with accounts and transactions (addresses under-fetching)
query GetCustomerWithDetails {
  customer(id: "1") {
    id
    firstName
    lastName
    email
    accounts {
      id
      accountNumber
      accountType
      balance
      transactions {
        id
        amount
        type
        description
        timestamp
      }
    }
  }
}

# Query only specific fields needed (addresses over-fetching)
query GetCustomerBasicInfo {
  customers {
    id
    firstName
    lastName
    email
  }
}

# Query with DataLoader batching - fetches multiple customers with their accounts efficiently
query GetMultipleCustomersWithAccounts {
  customers {
    id
    firstName
    lastName
    accounts {
      id
      accountNumber
      balance
    }
  }
}
```

### GraphQL Mutation Examples
```graphql
# Create customer
mutation CreateCustomer {
  createCustomer(input: {
    firstName: "Bob"
    lastName: "Wilson"
    email: "bob.wilson@email.com"
    phoneNumber: "+5566778899"
  }) {
    id
    firstName
    lastName
    email
  }
}

# Create account
mutation CreateAccount {
  createAccount(input: {
    accountNumber: "ACC004"
    accountType: CHECKING
    balance: "1000.00"
    customerId: "1"
  }) {
    id
    accountNumber
    accountType
    balance
    customer {
      firstName
      lastName
    }
  }
}
```

## Benefits of GraphQL over REST

### 1. **Under-fetching Solution**
- REST: Multiple API calls needed to get customer + accounts + transactions
  ```
  GET /api/customers/1
  GET /api/accounts/customer/1
  GET /api/transactions/account/1
  GET /api/transactions/account/2
  ```
- GraphQL: Single query gets all related data
  ```graphql
  query { customer(id: "1") { firstName accounts { transactions { amount } } } }
  ```

### 2. **Over-fetching Solution**
- REST: Always returns full object structure
  ```json
  {
    "id": 1,
    "firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@email.com",
    "phoneNumber": "+1234567890",
    "createdAt": "2023-01-01T10:00:00"
  }
  ```
- GraphQL: Returns only requested fields
  ```graphql
  query { customers { firstName email } }
  ```

### 3. **DataLoader Benefits**
- **Without DataLoader**: N+1 query problem
  - 1 query for customers
  - N queries for each customer's accounts
  - M queries for each account's transactions
  
- **With DataLoader**: Batched queries
  - 1 query for customers
  - 1 batched query for all accounts
  - 1 batched query for all transactions

## Key Features Implemented

1. **Complete CRUD Operations** for all entities via REST
2. **GraphQL Schema** with proper type definitions
3. **DataLoaders** for efficient batching:
   - `accountsByCustomerId` - batches account lookups by customer
   - `transactionsByAccountId` - batches transaction lookups by account
   - `accountById` - batches individual account lookups
4. **Resolvers** that utilize DataLoaders to prevent N+1 queries
5. **Sample data initialization** for testing
6. **H2 Database** for easy development and testing
7. **GraphiQL interface** at `/graphiql` for interactive queries

This implementation effectively demonstrates how GraphQL solves the under-fetching and over-fetching problems inherent in REST APIs while still leveraging the existing REST services as the backend data layer.