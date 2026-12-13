(ns eve.db.ds.entity-hash-handle-test
  "hash-entity on a handle-carrying entity (eve.db.ds.core/entity on a
   DB handle): the handle's atom is hashed by the host's identity hash.
   The JVM arm is System/identityHashCode, cljs goog/getUid, and
   ClojureDart / cherry take eve.process/identity-hash (the process
   adapter), so the same assertions hold on every host that runs them:
   one handle, one entity id -> one hash; equal entities hash equal;
   another conn's entity with the same id is a different entity."
  (:require
    [clojure.test :as t :refer [is deftest testing]]
    [eve.process :as proc]
    [eve.db.ds.core :as d]))

(deftest identity-hash-is-stable-per-object
  (let [a (atom 0) b (atom 0)]
    (is (= (proc/identity-hash a) (proc/identity-hash a)))
    (is (integer? (proc/identity-hash a)))
    (testing "two equal-valued objects are two identities"
      (is (not= (proc/identity-hash a) (proc/identity-hash b))))))

(deftest handle-entity-hash
  (let [c1 (d/create-conn {})
        _  (d/transact! c1 [{:db/id 1 :name "one"}])
        db1 (d/db c1)
        e1 (d/entity db1 1)
        e1b (d/entity db1 1)]
    (testing "same handle, same eid: equal and same hash"
      (is (= e1 e1b))
      (is (= (hash e1) (hash e1b)))
      (is (= (hash e1) (hash e1))))
    (testing "another conn, same eid and data: a different entity"
      (let [c2 (d/create-conn {})
            _  (d/transact! c2 [{:db/id 1 :name "one"}])
            e2 (d/entity (d/db c2) 1)]
        (is (not= e1 e2))))))
