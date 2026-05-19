#!/bin/bash
set -e
mvn clean package
docker build -t report_web_service .