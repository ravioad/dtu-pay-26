#!/bin/bash
set -e

# Try to build local dependecies too
pushd messaging-utilities
./clean.sh
popd 

pushd account-service
./clean.sh
popd

pushd token-service
./clean.sh
popd

pushd payment-service
./clean.sh
popd

pushd report-service
./clean.sh
popd

pushd customer-web-service
./clean.sh
popd

pushd merchant-web-service
./clean.sh
popd

pushd report-web-service
./clean.sh
popd

pushd end-to-end-tests
./clean.sh
popd