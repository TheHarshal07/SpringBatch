# Spring Batch

A hands-on learning project for understanding **Spring Batch** and building reliable, scalable batch-processing applications with Spring Boot.

## 📌 What is Spring Batch?

Spring Batch is a framework for processing large volumes of data in a reliable and structured way.

It is commonly used for:

- Data migration
- CSV/file processing
- Database processing
- Report generation
- ETL pipelines
- Scheduled data processing

---

## 🏗️ Spring Batch Architecture

The basic architecture of Spring Batch can be understood as:

```text
                         ┌──────────────┐
                         │     Job      │
                         └──────┬───────┘
                                │
                                ▼
                         ┌──────────────┐
                         │     Step     │
                         └──────┬───────┘
                                │
                    ┌───────────┼───────────┐
                    ▼           ▼           ▼
                ┌───────┐  ┌───────────┐  ┌────────┐
                │Reader │  │ Processor │  │ Writer │
                └───┬───┘  └─────┬─────┘  └───┬────┘
                    │             │             │
                    ▼             ▼             ▼
                  Input       Processing      Output
                  Data                         Data

                         ┌────────────────┐
                         │ JobRepository  │
                         └────────────────┘
