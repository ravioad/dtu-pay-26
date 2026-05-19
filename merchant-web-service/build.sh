#!/bin/bash
set -e
mvn clean package
docker build -t merchant_web_service .