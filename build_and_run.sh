#!/bin/bash
set -e

# Try to build local dependecies too
pushd messaging-utilities
./build.sh
popd

pushd account-service
./build.sh
popd

pushd token-service
./build.sh
popd

pushd payment-service
./build.sh
popd

pushd report-service
./build.sh
popd

pushd customer-web-service
./build.sh
popd

pushd merchant-web-service
./build.sh
popd

pushd report-web-service
./build.sh
popd

pushd end-to-end-tests
./deploy.sh
./test.sh
popd