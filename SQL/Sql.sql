create database mydb;
USE mydb;
CREATE TABLE users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) UNIQUE NOT NULL,
    age INT NOT NULL
);
SELECT * FROM users;

create Table Course(
		id 	bigint auto_increment primary key,
        title varchar(15) not NULL,
        description varchar(50) ,
        capacity int not null
); 
ALter table Course rename courses;
select *  from courses;
