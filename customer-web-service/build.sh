#!/bin/bash
set -e
mvn clean package
docker build -t customer_web_service .