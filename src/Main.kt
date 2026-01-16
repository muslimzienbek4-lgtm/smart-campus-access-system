abstract class Person(
    val id: Int,
    val name: String,
    val role: String
) {
    abstract fun getAccessLevel(): Int
}

class Student(
    id: Int,
    name: String,
    val major: String
) : Person(id, name, "Student") {

    override fun getAccessLevel(): Int {
        return 1
    }
}

class Lecturer(
    id: Int,
    name: String,
    val department: String
) : Person(id, name, "Lecturer") {

    override fun getAccessLevel(): Int {
        return 2
    }
}

class Staff(
    id: Int,
    name: String,
    val position: String
) : Person(id, name, "Staff") {

    override fun getAccessLevel(): Int {
        return 3
    }
}

open class Facility(
    val id: Int,
    val name: String,
    val requiredAccessLevel: Int
)

class Building(id: Int, name: String) : Facility(id, name, 1)
class Room(id: Int, name: String) : Facility(id, name, 2)
class Laboratory(id: Int, name: String) : Facility(id, name, 3)

interface AccessPolicy {
    fun canAccess(person: Person, facility: Facility): Boolean
}

class DefaultAccessPolicy : AccessPolicy {
    override fun canAccess(person: Person, facility: Facility): Boolean {
        return person.getAccessLevel() >= facility.requiredAccessLevel
    }
}

class AccessManager(private val policy: AccessPolicy) {

    private val permissions = mutableMapOf<Int, MutableList<Int>>()

    fun grantAccess(person: Person, facility: Facility) {
        permissions.getOrPut(person.id) { mutableListOf() }.add(facility.id)
    }

    fun revokeAccess(person: Person, facility: Facility) {
        permissions[person.id]?.remove(facility.id)
    }

    fun checkAccess(person: Person, facility: Facility): Boolean {
        val hasPermission = permissions[person.id]?.contains(facility.id) ?: false
        return hasPermission && policy.canAccess(person, facility)
    }
}

fun main() {

    val student = Student(1, "Aruzhan", "IT")
    val lecturer = Lecturer(2, "Dr. Smith", "Computer Science")

    val building = Building(1, "Main Building")
    val lab = Laboratory(2, "AI Laboratory")

    val policy = DefaultAccessPolicy()
    val accessManager = AccessManager(policy)

    accessManager.grantAccess(student, building)
    accessManager.grantAccess(lecturer, lab)

    println(accessManager.checkAccess(student, building)) // true
    println(accessManager.checkAccess(student, lab))      // false
    println(accessManager.checkAccess(lecturer, lab))     // true
}
